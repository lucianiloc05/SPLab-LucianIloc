type ElementType =
    | "FARM"
    | "ORCHARD"
    | "SECTION"
    | "TREE"
    | "HARVEST"
    | "TREATMENT"
    | "MAINTENANCE"
    | "QUALITY_GRADE"
    | "OBSERVATION";

type SummaryFormat = "json" | "text" | "csv";

interface FarmTreeNode {
    id: number;
    type: ElementType;
    name: string;
    attributes: Record<string, string | number | null>;
    children: FarmTreeNode[];
}

interface FarmSummary {
    rootId: number;
    rootName: string;
    rootType: ElementType;
    orchardCount: number;
    sectionCount: number;
    treeCount: number;
    totalAreaHectares: number;
    averageTreeAgeYears: number;
    totalHarvestKg: number;
    harvestCount: number;
    treatmentCount: number;
    totalTreatmentLiters: number;
    maintenanceCount: number;
    observationCount: number;
    averageQualityScore: number;
    gradeBreakdown: Record<string, number>;
}

interface FarmEvent {
    action: "FARM_CREATED" | "ELEMENT_ADDED" | "ELEMENT_DELETED";
    elementId: number;
    parentId: number | null;
    elementType: ElementType;
    elementName: string;
    timestamp: string;
}

interface FormattedSummaryResult {
    mediaType: string;
    body: string;
}

interface AsyncJobStatus {
    jobId: string;
    state: "PENDING" | "RUNNING" | "COMPLETED" | "FAILED";
    result: FormattedSummaryResult | null;
    error: string | null;
}

interface FieldSpec {
    key: string;
    label: string;
    inputType: "text" | "number" | "date" | "select" | "textarea";
    required?: boolean;
    step?: string;
    min?: string;
    max?: string;
    placeholder?: string;
    options?: string[];
}

const ALLOWED_CHILDREN: Partial<Record<ElementType, ElementType[]>> = {
    FARM: ["ORCHARD"],
    ORCHARD: ["SECTION"],
    SECTION: ["TREE"],
    TREE: ["HARVEST", "TREATMENT", "MAINTENANCE", "QUALITY_GRADE", "OBSERVATION"]
};

const CHILD_LABELS: Record<ElementType, string> = {
    FARM: "Apple Farm",
    ORCHARD: "Orchard",
    SECTION: "Section",
    TREE: "Apple Tree",
    HARVEST: "Harvest Record (kg)",
    TREATMENT: "Treatment Record",
    MAINTENANCE: "Maintenance Record",
    QUALITY_GRADE: "Quality Grade",
    OBSERVATION: "Observation / Note"
};

const FIELD_SPECS: Record<ElementType, FieldSpec[]> = {
    FARM: [
        { key: "name", label: "Farm Name", inputType: "text", required: true },
        { key: "location", label: "Location", inputType: "text", required: true }
    ],
    ORCHARD: [
        { key: "name", label: "Orchard Name", inputType: "text", required: true, placeholder: "e.g. North Slope" },
        { key: "areaHectares", label: "Area (hectares)", inputType: "number", required: true, step: "0.1", min: "0" }
    ],
    SECTION: [
        { key: "name", label: "Section Name", inputType: "text", required: true, placeholder: "e.g. Row A" },
        { key: "soilType", label: "Soil Type", inputType: "text", required: true, placeholder: "e.g. Loam, Clay" }
    ],
    TREE: [
        { key: "name", label: "Tree Name / Tag", inputType: "text", required: true, placeholder: "e.g. Tree #101" },
        { key: "variety", label: "Apple Variety", inputType: "text", required: true, placeholder: "e.g. Red Delicious" },
        { key: "ageYears", label: "Tree Age (years)", inputType: "number", required: true, step: "1", min: "0" }
    ],
    HARVEST: [
        { key: "name", label: "Harvest Label", inputType: "text", required: true, placeholder: "e.g. September Pick" },
        { key: "weightKg", label: "Weight (kg)", inputType: "number", required: true, step: "0.1", min: "0" },
        { key: "recordedDate", label: "Harvest Date", inputType: "date", required: true }
    ],
    TREATMENT: [
        { key: "name", label: "Treatment Label", inputType: "text", required: true, placeholder: "e.g. Spring Spray" },
        { key: "substance", label: "Substance", inputType: "text", required: true, placeholder: "e.g. Copper Sulfate" },
        { key: "dosageLiters", label: "Dosage (liters)", inputType: "number", required: true, step: "0.1", min: "0" },
        { key: "recordedDate", label: "Applied Date", inputType: "date", required: true }
    ],
    MAINTENANCE: [
        { key: "name", label: "Log Title", inputType: "text", required: true, placeholder: "e.g. Winter Prune" },
        { key: "actionType", label: "Action Type", inputType: "text", required: true, placeholder: "e.g. Pruning, Irrigation" },
        { key: "performedBy", label: "Performed By", inputType: "text", placeholder: "Optional worker name" },
        { key: "recordedDate", label: "Maintenance Date", inputType: "date", required: true }
    ],
    QUALITY_GRADE: [
        { key: "name", label: "Batch Label", inputType: "text", required: true, placeholder: "e.g. Batch Q1" },
        { key: "grade", label: "Grade", inputType: "select", required: true, options: ["A", "B", "C"] },
        { key: "score", label: "Score (0-100)", inputType: "number", required: true, step: "1", min: "0", max: "100" },
        { key: "recordedDate", label: "Graded Date", inputType: "date", required: true }
    ],
    OBSERVATION: [
        { key: "name", label: "Note Title", inputType: "text", required: true, placeholder: "e.g. Pest Inspection" },
        { key: "content", label: "Observation Details", inputType: "textarea", required: true, placeholder: "Healthy foliage..." },
        { key: "recordedDate", label: "Observed Date", inputType: "date", required: true }
    ]
};

// Application state
let farmsCache: FarmTreeNode[] = [];
let selectedNodeId: number | null = null;
let selectedFormat: SummaryFormat = "json";
let toastTimer: number | null = null;

// DOM helpers
function requireEl<T extends HTMLElement>(id: string): T {
    const el = document.getElementById(id);
    if (!el) {
        throw new Error(`Missing required DOM element: #${id}`);
    }
    return el as T;
}

const treeContainer = requireEl<HTMLDivElement>("tree-container");
const createFarmForm = requireEl<HTMLFormElement>("create-farm-form");
const farmNameInput = requireEl<HTMLInputElement>("farm-name");
const farmLocationInput = requireEl<HTMLInputElement>("farm-location");
const refreshBtn = requireEl<HTMLButtonElement>("refresh-btn");
const sseBadge = requireEl<HTMLSpanElement>("sse-badge");
const toastEl = requireEl<HTMLDivElement>("toast");

const nodeEmptyEl = requireEl<HTMLDivElement>("node-empty");
const nodeDetailsEl = requireEl<HTMLDivElement>("node-details");
const detailBadgeEl = requireEl<HTMLSpanElement>("detail-badge");
const detailNameEl = requireEl<HTMLHeadingElement>("detail-name");
const detailIdEl = requireEl<HTMLSpanElement>("detail-id");
const detailAttributesEl = requireEl<HTMLDListElement>("detail-attributes");
const deleteNodeBtn = requireEl<HTMLButtonElement>("delete-node-btn");
const addChildSectionEl = requireEl<HTMLDivElement>("add-child-section");
const addChildForm = requireEl<HTMLFormElement>("add-child-form");
const childTypeSelect = requireEl<HTMLSelectElement>("child-type-select");
const dynamicFieldsEl = requireEl<HTMLDivElement>("dynamic-fields");

const summaryEmptyEl = requireEl<HTMLDivElement>("summary-empty");
const summarySectionEl = requireEl<HTMLDivElement>("summary-section");
const summaryCardsEl = requireEl<HTMLDivElement>("summary-cards");
const summaryRawWrapperEl = requireEl<HTMLDivElement>("summary-raw-wrapper");
const summaryRawEl = requireEl<HTMLPreElement>("summary-raw");
const copySummaryBtn = requireEl<HTMLButtonElement>("copy-summary-btn");
const asyncExportBtn = requireEl<HTMLButtonElement>("async-export-btn");
const sseFeedEl = requireEl<HTMLUListElement>("sse-feed");
const clearFeedBtn = requireEl<HTMLButtonElement>("clear-feed-btn");

function showToast(message: string, isError = false): void {
    toastEl.textContent = message;
    toastEl.classList.remove("hidden", "error");
    if (isError) {
        toastEl.classList.add("error");
    }
    if (toastTimer !== null) {
        window.clearTimeout(toastTimer);
    }
    toastTimer = window.setTimeout(() => {
        toastEl.classList.add("hidden");
    }, 3200);
}

async function apiJson<T>(url: string, options?: RequestInit): Promise<T> {
    const response = await fetch(url, options);
    if (!response.ok) {
        let errorMessage = `Request failed (${response.status})`;
        try {
            const payload = (await response.json()) as { error?: string };
            if (payload.error) {
                errorMessage = payload.error;
            }
        } catch {
            // fallback to HTTP status
        }
        throw new Error(errorMessage);
    }
    if (response.status === 204) {
        return undefined as T;
    }
    return (await response.json()) as T;
}

function findNodeById(nodes: FarmTreeNode[], id: number): FarmTreeNode | null {
    for (const node of nodes) {
        if (node.id === id) {
            return node;
        }
        const nested = findNodeById(node.children, id);
        if (nested) {
            return nested;
        }
    }
    return null;
}

function todayIsoDate(): string {
    return new Date().toISOString().slice(0, 10);
}

// Tree Rendering (<view>)
function renderTree(): void {
    treeContainer.innerHTML = "";
    if (farmsCache.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent = "No farms yet. Create your first Apple Farm above.";
        treeContainer.appendChild(empty);
        return;
    }
    treeContainer.appendChild(buildTreeList(farmsCache, true));
}

function buildTreeList(nodes: FarmTreeNode[], isRoot: boolean): HTMLUListElement {
    const ul = document.createElement("ul");
    ul.className = isRoot ? "tree-list root-list" : "tree-list";

    for (const node of nodes) {
        const li = document.createElement("li");
        const button = document.createElement("button");
        button.type = "button";
        button.className = node.id === selectedNodeId ? "tree-item-btn selected" : "tree-item-btn";

        const badge = document.createElement("span");
        badge.className = `type-badge badge-${node.type}`;
        badge.textContent = node.type.replace("_", " ");

        const label = document.createElement("span");
        label.textContent = node.name;

        button.appendChild(badge);
        button.appendChild(label);
        button.addEventListener("click", () => {
            void selectNode(node.id);
        });

        li.appendChild(button);
        if (node.children.length > 0) {
            li.appendChild(buildTreeList(node.children, false));
        }
        ul.appendChild(li);
    }
    return ul;
}

// Inspector & Context-Aware <add> Form
function renderInspector(node: FarmTreeNode | null): void {
    if (!node) {
        nodeEmptyEl.classList.remove("hidden");
        nodeDetailsEl.classList.add("hidden");
        return;
    }

    nodeEmptyEl.classList.add("hidden");
    nodeDetailsEl.classList.remove("hidden");

    detailBadgeEl.className = `type-badge badge-${node.type}`;
    detailBadgeEl.textContent = node.type.replace("_", " ");
    detailNameEl.textContent = node.name;
    detailIdEl.textContent = `Element #${node.id} · ${node.children.length} direct child(ren)`;

    detailAttributesEl.innerHTML = "";
    const entries = Object.entries(node.attributes);
    if (entries.length === 0) {
        const dt = document.createElement("dt");
        dt.textContent = "Attributes";
        const dd = document.createElement("dd");
        dd.textContent = "None";
        detailAttributesEl.append(dt, dd);
    } else {
        for (const [key, value] of entries) {
            const dt = document.createElement("dt");
            dt.textContent = key;
            const dd = document.createElement("dd");
            dd.textContent = value === null ? "—" : String(value);
            detailAttributesEl.append(dt, dd);
        }
    }

    const allowed = ALLOWED_CHILDREN[node.type];
    if (!allowed || allowed.length === 0) {
        addChildSectionEl.classList.add("hidden");
        return;
    }

    addChildSectionEl.classList.remove("hidden");
    childTypeSelect.innerHTML = "";
    for (const childType of allowed) {
        const opt = document.createElement("option");
        opt.value = childType;
        opt.textContent = CHILD_LABELS[childType];
        childTypeSelect.appendChild(opt);
    }
    renderDynamicFields(allowed[0]);
}

function renderDynamicFields(type: ElementType): void {
    dynamicFieldsEl.innerHTML = "";
    const specs = FIELD_SPECS[type];

    for (const spec of specs) {
        const label = document.createElement("label");
        label.className = "field-label";
        label.htmlFor = `dyn-${spec.key}`;
        label.textContent = spec.label;
        dynamicFieldsEl.appendChild(label);

        if (spec.inputType === "select" && spec.options) {
            const select = document.createElement("select");
            select.id = `dyn-${spec.key}`;
            select.name = spec.key;
            for (const optionVal of spec.options) {
                const option = document.createElement("option");
                option.value = optionVal;
                option.textContent = `Grade ${optionVal}`;
                select.appendChild(option);
            }
            dynamicFieldsEl.appendChild(select);
        } else if (spec.inputType === "textarea") {
            const textarea = document.createElement("textarea");
            textarea.id = `dyn-${spec.key}`;
            textarea.name = spec.key;
            textarea.rows = 3;
            textarea.required = Boolean(spec.required);
            if (spec.placeholder) {
                textarea.placeholder = spec.placeholder;
            }
            dynamicFieldsEl.appendChild(textarea);
        } else {
            const input = document.createElement("input");
            input.id = `dyn-${spec.key}`;
            input.name = spec.key;
            input.type = spec.inputType;
            input.required = Boolean(spec.required);
            if (spec.step) input.step = spec.step;
            if (spec.min) input.min = spec.min;
            if (spec.max) input.max = spec.max;
            if (spec.placeholder) input.placeholder = spec.placeholder;
            if (spec.inputType === "date") {
                input.value = todayIsoDate();
            }
            dynamicFieldsEl.appendChild(input);
        }
    }
}

// Summary Rendering (<summary> + Strategy Switcher)
async function loadSummary(elementId: number): Promise<void> {
    summaryEmptyEl.classList.add("hidden");
    summarySectionEl.classList.remove("hidden");

    try {
        const response = await fetch(`/api/elements/${elementId}/summary?format=${selectedFormat}`);
        if (!response.ok) {
            throw new Error(`Summary request failed (${response.status})`);
        }

        if (selectedFormat === "json") {
            const summary = (await response.json()) as FarmSummary;
            renderSummaryCards(summary);
            summaryCardsEl.classList.remove("hidden");
            summaryRawWrapperEl.classList.add("hidden");
        } else {
            const text = await response.text();
            summaryRawEl.textContent = text;
            summaryCardsEl.classList.add("hidden");
            summaryRawWrapperEl.classList.remove("hidden");
        }
    } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to load summary";
        showToast(message, true);
    }
}

function renderSummaryCards(s: FarmSummary): void {
    const gradeA = s.gradeBreakdown["A"] ?? 0;
    const gradeB = s.gradeBreakdown["B"] ?? 0;
    const gradeC = s.gradeBreakdown["C"] ?? 0;

    const cards: Array<{ label: string; value: string; sub: string; accentRed?: boolean }> = [
        { label: "Total Harvest", value: `${s.totalHarvestKg.toFixed(2)} kg`, sub: `${s.harvestCount} pick(s)`, accentRed: true },
        { label: "Quality Score", value: s.averageQualityScore.toFixed(1), sub: `A: ${gradeA} · B: ${gradeB} · C: ${gradeC}`, accentRed: true },
        { label: "Orchards", value: String(s.orchardCount), sub: `${s.totalAreaHectares.toFixed(2)} ha total` },
        { label: "Sections", value: String(s.sectionCount), sub: "Active blocks" },
        { label: "Apple Trees", value: String(s.treeCount), sub: `Avg age: ${s.averageTreeAgeYears.toFixed(1)} yrs` },
        { label: "Treatments", value: String(s.treatmentCount), sub: `${s.totalTreatmentLiters.toFixed(2)} L applied` },
        { label: "Maintenance", value: String(s.maintenanceCount), sub: "Recorded tasks" },
        { label: "Observations", value: String(s.observationCount), sub: "Field notes" }
    ];

    summaryCardsEl.innerHTML = "";
    for (const card of cards) {
        const div = document.createElement("div");
        div.className = card.accentRed ? "stat-card accent-red" : "stat-card";

        const labelEl = document.createElement("div");
        labelEl.className = "stat-label";
        labelEl.textContent = card.label;

        const valEl = document.createElement("div");
        valEl.className = "stat-value";
        valEl.textContent = card.value;

        const subEl = document.createElement("div");
        subEl.className = "stat-sub";
        subEl.textContent = card.sub;

        div.append(labelEl, valEl, subEl);
        summaryCardsEl.appendChild(div);
    }
}

async function triggerAsyncCsvExport(): Promise<void> {
    if (selectedNodeId === null) {
        return;
    }
    try {
        const job = await apiJson<AsyncJobStatus>(
            `/api/elements/${selectedNodeId}/summary/async?format=csv`,
            { method: "POST" }
        );
        showToast(`Async CSV job started (${job.jobId.slice(0, 8)}...)`);

        for (let attempt = 0; attempt < 20; attempt++) {
            await new Promise<void>((resolve) => window.setTimeout(resolve, 250));
            const status = await apiJson<AsyncJobStatus>(`/api/jobs/${job.jobId}`);
            if (status.state === "COMPLETED" && status.result) {
                downloadTextFile(`redapple-summary-${selectedNodeId}.csv`, status.result.body, "text/csv");
                showToast("Async CSV summary downloaded!");
                return;
            }
            if (status.state === "FAILED") {
                throw new Error(status.error ?? "Async export failed");
            }
        }
        throw new Error("Async export timed out.");
    } catch (err) {
        showToast(err instanceof Error ? err.message : "Async export failed", true);
    }
}

function downloadTextFile(filename: string, content: string, mimeType: string): void {
    const blob = new Blob([content], { type: mimeType });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
}

// Data Loading & Selection
async function refreshFarms(): Promise<void> {
    try {
        farmsCache = await apiJson<FarmTreeNode[]>("/api/farms");
        if (selectedNodeId !== null && !findNodeById(farmsCache, selectedNodeId)) {
            selectedNodeId = null;
        }
        renderTree();
        const activeNode = selectedNodeId !== null ? findNodeById(farmsCache, selectedNodeId) : null;
        renderInspector(activeNode);
        if (activeNode) {
            await loadSummary(activeNode.id);
        } else {
            summaryEmptyEl.classList.remove("hidden");
            summarySectionEl.classList.add("hidden");
        }
    } catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to fetch farms", true);
    }
}

async function selectNode(id: number): Promise<void> {
    selectedNodeId = id;
    renderTree();
    try {
        const node = await apiJson<FarmTreeNode>(`/api/elements/${id}`);
        renderInspector(node);
        await loadSummary(id);
    } catch (err) {
        showToast(err instanceof Error ? err.message : "Could not load node", true);
    }
}

// Live SSE Observer Connection
function connectSse(): void {
    const source = new EventSource("/api/farms/sse");

    source.onopen = () => {
        sseBadge.textContent = "SSE: Connected";
        sseBadge.className = "sse-badge connected";
    };

    source.onerror = () => {
        sseBadge.textContent = "SSE: Reconnecting...";
        sseBadge.className = "sse-badge disconnected";
    };

    source.onmessage = (event: MessageEvent<string>) => {
        try {
            const payload = JSON.parse(event.data) as FarmEvent;
            appendActivityEntry(payload);
            void refreshFarms();
        } catch {
            // ignore non-JSON keepalives
        }
    };
}

function appendActivityEntry(evt: FarmEvent): void {
    const placeholder = sseFeedEl.querySelector(".feed-empty");
    if (placeholder) {
        placeholder.remove();
    }
    const li = document.createElement("li");
    const time = new Date(evt.timestamp).toLocaleTimeString();
    li.textContent = `[${time}] ${evt.action} — ${evt.elementType}: ${evt.elementName} (#${evt.elementId})`;
    sseFeedEl.prepend(li);
}

// Event Listeners
createFarmForm.addEventListener("submit", async (e: SubmitEvent) => {
    e.preventDefault();
    const name = farmNameInput.value.trim();
    const location = farmLocationInput.value.trim();
    if (!name || !location) return;

    try {
        const created = await apiJson<{ id: number; name: string }>("/api/farms", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ type: "FARM", name, location })
        });
        farmNameInput.value = "";
        farmLocationInput.value = "";
        selectedNodeId = created.id;
        showToast(`Created Apple Farm "${created.name}"`);
        await refreshFarms();
    } catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to create farm", true);
    }
});

childTypeSelect.addEventListener("change", () => {
    renderDynamicFields(childTypeSelect.value as ElementType);
});

addChildForm.addEventListener("submit", async (e: SubmitEvent) => {
    e.preventDefault();
    if (selectedNodeId === null) return;

    const childType = childTypeSelect.value as ElementType;
    const specs = FIELD_SPECS[childType];
    const body: Record<string, string | number> = { type: childType };

    for (const spec of specs) {
        const field = document.getElementById(`dyn-${spec.key}`) as
            | HTMLInputElement
            | HTMLSelectElement
            | HTMLTextAreaElement
            | null;
        if (!field) continue;
        const raw = field.value.trim();
        if (raw === "" && !spec.required) continue;
        body[spec.key] = spec.inputType === "number" ? Number(raw) : raw;
    }

    try {
        const created = await apiJson<{ id: number; name: string }>(
            `/api/elements/${selectedNodeId}/children`,
            {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(body)
            }
        );
        showToast(`Added ${childType}: "${created.name}"`);
        addChildForm.reset();
        renderDynamicFields(childType);
        await refreshFarms();
    } catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to add child element", true);
    }
});

deleteNodeBtn.addEventListener("click", async () => {
    if (selectedNodeId === null) return;
    const targetId = selectedNodeId;
    try {
        await apiJson<void>(`/api/elements/${targetId}`, { method: "DELETE" });
        selectedNodeId = null;
        showToast(`Deleted element #${targetId}`);
        await refreshFarms();
    } catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to delete element", true);
    }
});

document.querySelectorAll<HTMLButtonElement>(".tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
        const format = btn.dataset.format as SummaryFormat | undefined;
        if (!format) return;
        selectedFormat = format;
        document.querySelectorAll<HTMLButtonElement>(".tab-btn").forEach((b) => {
            b.classList.toggle("active", b === btn);
        });
        if (selectedNodeId !== null) {
            void loadSummary(selectedNodeId);
        }
    });
});

copySummaryBtn.addEventListener("click", async () => {
    const content = summaryRawEl.textContent ?? "";
    if (!content) return;
    try {
        await navigator.clipboard.writeText(content);
        showToast("Summary copied to clipboard!");
    } catch {
        showToast("Clipboard access unavailable in this context.", true);
    }
});

asyncExportBtn.addEventListener("click", () => {
    void triggerAsyncCsvExport();
});

refreshBtn.addEventListener("click", () => {
    void refreshFarms();
});

clearFeedBtn.addEventListener("click", () => {
    sseFeedEl.innerHTML = '<li class="feed-empty">Waiting for live farm events...</li>';
});

// Boot
connectSse();
void refreshFarms();
