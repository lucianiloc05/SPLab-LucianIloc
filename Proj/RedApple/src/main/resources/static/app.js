"use strict";
const ALLOWED_CHILDREN = {
    FARM: ["ORCHARD"],
    ORCHARD: ["SECTION"],
    SECTION: ["TREE"],
    TREE: ["HARVEST", "TREATMENT", "MAINTENANCE", "QUALITY_GRADE", "OBSERVATION"]
};
const CHILD_LABELS = {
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
const FIELD_SPECS = {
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
let farmsCache = [];
let selectedNodeId = null;
let selectedFormat = "json";
let toastTimer = null;
// DOM helpers
function requireEl(id) {
    const el = document.getElementById(id);
    if (!el) {
        throw new Error(`Missing required DOM element: #${id}`);
    }
    return el;
}
const treeContainer = requireEl("tree-container");
const createFarmForm = requireEl("create-farm-form");
const farmNameInput = requireEl("farm-name");
const farmLocationInput = requireEl("farm-location");
const refreshBtn = requireEl("refresh-btn");
const sseBadge = requireEl("sse-badge");
const toastEl = requireEl("toast");
const nodeEmptyEl = requireEl("node-empty");
const nodeDetailsEl = requireEl("node-details");
const detailBadgeEl = requireEl("detail-badge");
const detailNameEl = requireEl("detail-name");
const detailIdEl = requireEl("detail-id");
const detailAttributesEl = requireEl("detail-attributes");
const deleteNodeBtn = requireEl("delete-node-btn");
const addChildSectionEl = requireEl("add-child-section");
const addChildForm = requireEl("add-child-form");
const childTypeSelect = requireEl("child-type-select");
const dynamicFieldsEl = requireEl("dynamic-fields");
const summaryEmptyEl = requireEl("summary-empty");
const summarySectionEl = requireEl("summary-section");
const summaryCardsEl = requireEl("summary-cards");
const summaryRawWrapperEl = requireEl("summary-raw-wrapper");
const summaryRawEl = requireEl("summary-raw");
const copySummaryBtn = requireEl("copy-summary-btn");
const asyncExportBtn = requireEl("async-export-btn");
const sseFeedEl = requireEl("sse-feed");
const clearFeedBtn = requireEl("clear-feed-btn");
function showToast(message, isError = false) {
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
async function apiJson(url, options) {
    const response = await fetch(url, options);
    if (!response.ok) {
        let errorMessage = `Request failed (${response.status})`;
        try {
            const payload = (await response.json());
            if (payload.error) {
                errorMessage = payload.error;
            }
        }
        catch {
            // fallback to HTTP status
        }
        throw new Error(errorMessage);
    }
    if (response.status === 204) {
        return undefined;
    }
    return (await response.json());
}
function findNodeById(nodes, id) {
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
function todayIsoDate() {
    return new Date().toISOString().slice(0, 10);
}
// Tree Rendering (<view>)
function renderTree() {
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
function buildTreeList(nodes, isRoot) {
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
function renderInspector(node) {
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
    }
    else {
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
function renderDynamicFields(type) {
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
        }
        else if (spec.inputType === "textarea") {
            const textarea = document.createElement("textarea");
            textarea.id = `dyn-${spec.key}`;
            textarea.name = spec.key;
            textarea.rows = 3;
            textarea.required = Boolean(spec.required);
            if (spec.placeholder) {
                textarea.placeholder = spec.placeholder;
            }
            dynamicFieldsEl.appendChild(textarea);
        }
        else {
            const input = document.createElement("input");
            input.id = `dyn-${spec.key}`;
            input.name = spec.key;
            input.type = spec.inputType;
            input.required = Boolean(spec.required);
            if (spec.step)
                input.step = spec.step;
            if (spec.min)
                input.min = spec.min;
            if (spec.max)
                input.max = spec.max;
            if (spec.placeholder)
                input.placeholder = spec.placeholder;
            if (spec.inputType === "date") {
                input.value = todayIsoDate();
            }
            dynamicFieldsEl.appendChild(input);
        }
    }
}
// Summary Rendering (<summary> + Strategy Switcher)
async function loadSummary(elementId) {
    summaryEmptyEl.classList.add("hidden");
    summarySectionEl.classList.remove("hidden");
    try {
        const response = await fetch(`/api/elements/${elementId}/summary?format=${selectedFormat}`);
        if (!response.ok) {
            throw new Error(`Summary request failed (${response.status})`);
        }
        if (selectedFormat === "json") {
            const summary = (await response.json());
            renderSummaryCards(summary);
            summaryCardsEl.classList.remove("hidden");
            summaryRawWrapperEl.classList.add("hidden");
        }
        else {
            const text = await response.text();
            summaryRawEl.textContent = text;
            summaryCardsEl.classList.add("hidden");
            summaryRawWrapperEl.classList.remove("hidden");
        }
    }
    catch (err) {
        const message = err instanceof Error ? err.message : "Failed to load summary";
        showToast(message, true);
    }
}
function renderSummaryCards(s) {
    const gradeA = s.gradeBreakdown["A"] ?? 0;
    const gradeB = s.gradeBreakdown["B"] ?? 0;
    const gradeC = s.gradeBreakdown["C"] ?? 0;
    const cards = [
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
async function triggerAsyncCsvExport() {
    if (selectedNodeId === null) {
        return;
    }
    try {
        const job = await apiJson(`/api/elements/${selectedNodeId}/summary/async?format=csv`, { method: "POST" });
        showToast(`Async CSV job started (${job.jobId.slice(0, 8)}...)`);
        for (let attempt = 0; attempt < 20; attempt++) {
            await new Promise((resolve) => window.setTimeout(resolve, 250));
            const status = await apiJson(`/api/jobs/${job.jobId}`);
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
    }
    catch (err) {
        showToast(err instanceof Error ? err.message : "Async export failed", true);
    }
}
function downloadTextFile(filename, content, mimeType) {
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
async function refreshFarms() {
    try {
        farmsCache = await apiJson("/api/farms");
        if (selectedNodeId !== null && !findNodeById(farmsCache, selectedNodeId)) {
            selectedNodeId = null;
        }
        renderTree();
        const activeNode = selectedNodeId !== null ? findNodeById(farmsCache, selectedNodeId) : null;
        renderInspector(activeNode);
        if (activeNode) {
            await loadSummary(activeNode.id);
        }
        else {
            summaryEmptyEl.classList.remove("hidden");
            summarySectionEl.classList.add("hidden");
        }
    }
    catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to fetch farms", true);
    }
}
async function selectNode(id) {
    selectedNodeId = id;
    renderTree();
    try {
        const node = await apiJson(`/api/elements/${id}`);
        renderInspector(node);
        await loadSummary(id);
    }
    catch (err) {
        showToast(err instanceof Error ? err.message : "Could not load node", true);
    }
}
// Live SSE Observer Connection
function connectSse() {
    const source = new EventSource("/api/farms/sse");
    source.onopen = () => {
        sseBadge.textContent = "SSE: Connected";
        sseBadge.className = "sse-badge connected";
    };
    source.onerror = () => {
        sseBadge.textContent = "SSE: Reconnecting...";
        sseBadge.className = "sse-badge disconnected";
    };
    source.onmessage = (event) => {
        try {
            const payload = JSON.parse(event.data);
            appendActivityEntry(payload);
            void refreshFarms();
        }
        catch {
            // ignore non-JSON keepalives
        }
    };
}
function appendActivityEntry(evt) {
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
createFarmForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const name = farmNameInput.value.trim();
    const location = farmLocationInput.value.trim();
    if (!name || !location)
        return;
    try {
        const created = await apiJson("/api/farms", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ type: "FARM", name, location })
        });
        farmNameInput.value = "";
        farmLocationInput.value = "";
        selectedNodeId = created.id;
        showToast(`Created Apple Farm "${created.name}"`);
        await refreshFarms();
    }
    catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to create farm", true);
    }
});
childTypeSelect.addEventListener("change", () => {
    renderDynamicFields(childTypeSelect.value);
});
addChildForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (selectedNodeId === null)
        return;
    const childType = childTypeSelect.value;
    const specs = FIELD_SPECS[childType];
    const body = { type: childType };
    for (const spec of specs) {
        const field = document.getElementById(`dyn-${spec.key}`);
        if (!field)
            continue;
        const raw = field.value.trim();
        if (raw === "" && !spec.required)
            continue;
        body[spec.key] = spec.inputType === "number" ? Number(raw) : raw;
    }
    try {
        const created = await apiJson(`/api/elements/${selectedNodeId}/children`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        showToast(`Added ${childType}: "${created.name}"`);
        addChildForm.reset();
        renderDynamicFields(childType);
        await refreshFarms();
    }
    catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to add child element", true);
    }
});
deleteNodeBtn.addEventListener("click", async () => {
    if (selectedNodeId === null)
        return;
    const targetId = selectedNodeId;
    try {
        await apiJson(`/api/elements/${targetId}`, { method: "DELETE" });
        selectedNodeId = null;
        showToast(`Deleted element #${targetId}`);
        await refreshFarms();
    }
    catch (err) {
        showToast(err instanceof Error ? err.message : "Failed to delete element", true);
    }
});
document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
        const format = btn.dataset.format;
        if (!format)
            return;
        selectedFormat = format;
        document.querySelectorAll(".tab-btn").forEach((b) => {
            b.classList.toggle("active", b === btn);
        });
        if (selectedNodeId !== null) {
            void loadSummary(selectedNodeId);
        }
    });
});
copySummaryBtn.addEventListener("click", async () => {
    const content = summaryRawEl.textContent ?? "";
    if (!content)
        return;
    try {
        await navigator.clipboard.writeText(content);
        showToast("Summary copied to clipboard!");
    }
    catch {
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
