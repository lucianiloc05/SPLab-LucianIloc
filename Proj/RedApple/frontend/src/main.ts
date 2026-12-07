import { addChild, createFarm, deleteElement, editElement, exportCsvFile, getElement, getFarms, seedDemo } from "./api.js";
import { ElementType, FarmEvent, FarmTreeNode, LABELS, ReportMode, TabName } from "./types.js";
import { findNode, readFields, renderFields, renderManage, renderReport, renderTree } from "./views.js";

const $ = <T extends HTMLElement>(id: string): T => document.getElementById(id) as T;

let farms: FarmTreeNode[] = [];
let selectedId: number | null = null;
let reportMode: ReportMode = "overview";
let toastTimer: number | null = null;

function toast(msg: string, isError = false): void {
    const el = $("toast");
    el.textContent = msg;
    el.className = isError ? "toast error" : "toast";
    if (toastTimer !== null) window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(() => el.classList.add("hidden"), 3000);
}

function setTab(tab: TabName): void {
    document.querySelectorAll<HTMLButtonElement>(".tab").forEach((b) =>
        b.classList.toggle("active", b.dataset.tab === tab)
    );
    (["orchards", "manage", "reports"] as TabName[]).forEach((name) =>
        $(`tab-${name}`).classList.toggle("hidden", name !== tab)
    );
    if (tab === "reports") void renderReport(selectedId, reportMode);
}

function updateSelectionBar(): void {
    const node = findNode(farms, selectedId);
    $("selection-bar").classList.toggle("hidden", node === null);
    if (!node) return;
    $("sel-badge").className = `badge badge-${node.type}`;
    $("sel-badge").textContent = LABELS[node.type];
    $("sel-name").textContent = node.name;
}

async function refresh(): Promise<void> {
    try {
        farms = await getFarms();
        if (!findNode(farms, selectedId)) selectedId = null;
        renderTree(farms, selectedId, (id) => void select(id));
        updateSelectionBar();
        renderManage(findNode(farms, selectedId));
        await renderReport(selectedId, reportMode);
    } catch (e) {
        toast(e instanceof Error ? e.message : "Failed to load farms", true);
    }
}

async function select(id: number): Promise<void> {
    selectedId = id;
    renderTree(farms, selectedId, (nodeId) => void select(nodeId));
    updateSelectionBar();
    try {
        renderManage(await getElement(id));
        await renderReport(id, reportMode);
    } catch (e) {
        toast(e instanceof Error ? e.message : "Failed to load item", true);
    }
}

// Tabs & Header buttons
document.querySelectorAll<HTMLButtonElement>(".tab").forEach((b) =>
    b.addEventListener("click", () => setTab(b.dataset.tab as TabName))
);
$("go-manage").onclick = () => setTab("manage");
$("go-reports").onclick = () => setTab("reports");
$("refresh-btn").onclick = () => void refresh();

$("seed-btn").onclick = async () => {
    try {
        toast((await seedDemo()).message);
        await refresh();
    } catch (e) {
        toast(e instanceof Error ? e.message : "Could not load sample farms", true);
    }
};

// Create Farm
$<HTMLFormElement>("create-farm-form").onsubmit = async (e) => {
    e.preventDefault();
    const name = $<HTMLInputElement>("farm-name").value.trim();
    const loc = $<HTMLInputElement>("farm-location").value.trim();
    if (!name || !loc) return;
    try {
        const created = await createFarm(name, loc);
        $<HTMLInputElement>("farm-name").value = "";
        $<HTMLInputElement>("farm-location").value = "";
        selectedId = created.id;
        toast(`Created "${created.name}"`);
        await refresh();
    } catch (err) {
        toast(err instanceof Error ? err.message : "Could not create farm", true);
    }
};

// Edit, Add Child & Delete
$<HTMLSelectElement>("child-type").onchange = () => {
    renderFields($("add-fields"), $<HTMLSelectElement>("child-type").value as ElementType, "add");
};

$<HTMLFormElement>("edit-form").onsubmit = async (e) => {
    e.preventDefault();
    const node = findNode(farms, selectedId);
    if (!node) return;
    try {
        const updated = await editElement(node.id, readFields(node.type, "edit"));
        toast(`Saved "${updated.name}"`);
        await refresh();
    } catch (err) {
        toast(err instanceof Error ? err.message : "Could not save changes", true);
    }
};

$<HTMLFormElement>("add-form").onsubmit = async (e) => {
    e.preventDefault();
    if (selectedId === null) return;
    const type = $<HTMLSelectElement>("child-type").value as ElementType;
    try {
        const created = await addChild(selectedId, readFields(type, "add"));
        toast(`Added ${LABELS[type]}: "${created.name}"`);
        renderFields($("add-fields"), type, "add");
        await refresh();
    } catch (err) {
        toast(err instanceof Error ? err.message : "Could not add item", true);
    }
};

$("delete-btn").onclick = async () => {
    if (selectedId === null) return;
    try {
        await deleteElement(selectedId);
        selectedId = null;
        toast("Item removed.");
        await refresh();
        setTab("orchards");
    } catch (err) {
        toast(err instanceof Error ? err.message : "Could not remove item", true);
    }
};

// Reports & CSV Export
document.querySelectorAll<HTMLButtonElement>(".format-btn").forEach((b) =>
    b.addEventListener("click", () => {
        reportMode = b.dataset.mode as ReportMode;
        document.querySelectorAll<HTMLButtonElement>(".format-btn").forEach((x) => x.classList.toggle("active", x === b));
        void renderReport(selectedId, reportMode);
    })
);

$("copy-btn").onclick = async () => {
    const text = $("summary-raw").textContent ?? "";
    if (!text) return;
    await navigator.clipboard.writeText(text);
    toast("Copied!");
};

$("download-csv-btn").onclick = async () => {
    if (selectedId === null) return;
    try {
        const csv = await exportCsvFile(selectedId);
        const url = URL.createObjectURL(new Blob([csv], { type: "text/csv" }));
        const a = document.createElement("a");
        a.href = url;
        a.download = `redapple-report-${selectedId}.csv`;
        a.click();
        URL.revokeObjectURL(url);
        toast("CSV downloaded!");
    } catch (err) {
        toast(err instanceof Error ? err.message : "Export failed", true);
    }
};

// Live Updates Feed
$("clear-feed-btn").onclick = () => {
    $("activity-feed").innerHTML = '<li class="muted">Waiting for changes...</li>';
};

const verbs: Record<FarmEvent["action"], string> = {
    FARM_CREATED: "Created",
    ELEMENT_ADDED: "Added",
    ELEMENT_UPDATED: "Updated",
    ELEMENT_DELETED: "Removed"
};

const sse = new EventSource("/api/farms/sse");
sse.onopen = () => {
    $("live-status").className = "live-pill";
    $("live-status").textContent = "Live Updates";
};
sse.onerror = () => {
    $("live-status").className = "live-pill offline";
    $("live-status").textContent = "Reconnecting...";
};
sse.onmessage = (msg: MessageEvent<string>) => {
    const evt = JSON.parse(msg.data) as FarmEvent;
    const feed = $("activity-feed");
    if (feed.firstElementChild?.classList.contains("muted")) feed.innerHTML = "";
    const li = document.createElement("li");
    li.textContent = `${new Date(evt.timestamp).toLocaleTimeString()} — ${verbs[evt.action]} ${LABELS[evt.elementType]}: "${evt.elementName}"`;
    feed.prepend(li);
    void refresh();
};

void refresh();
