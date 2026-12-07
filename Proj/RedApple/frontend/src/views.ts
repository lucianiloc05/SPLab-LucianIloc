import { getSummary, getSummaryText } from "./api.js";
import { ALLOWED_CHILDREN, ElementType, FarmSummary, FarmTreeNode, FIELDS, LABELS, ReportMode } from "./types.js";

const $ = <T extends HTMLElement>(id: string): T => document.getElementById(id) as T;

export function findNode(nodes: FarmTreeNode[], id: number | null): FarmTreeNode | null {
    if (id === null) return null;
    for (const node of nodes) {
        if (node.id === id) return node;
        const found = findNode(node.children, id);
        if (found) return found;
    }
    return null;
}

export function renderFields(
    container: HTMLElement,
    type: ElementType,
    prefix: string,
    values?: Record<string, string | number | null>
): void {
    container.innerHTML = "";
    const today = new Date().toISOString().slice(0, 10);

    for (const f of FIELDS[type]) {
        const id = `${prefix}-${f.key}`;
        const label = document.createElement("label");
        label.htmlFor = id;
        label.textContent = f.label;
        container.appendChild(label);

        const initial = values?.[f.key];
        let input: HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement;

        if (f.kind === "select" && f.options) {
            const sel = document.createElement("select");
            f.options.forEach((opt) => {
                const o = document.createElement("option");
                o.value = opt;
                o.textContent = `Grade ${opt}`;
                if (initial === opt) o.selected = true;
                sel.appendChild(o);
            });
            input = sel;
        } else if (f.kind === "textarea") {
            const ta = document.createElement("textarea");
            ta.rows = 3;
            ta.required = Boolean(f.required);
            if (initial != null) ta.value = String(initial);
            input = ta;
        } else {
            const inp = document.createElement("input");
            inp.type = f.kind;
            inp.required = Boolean(f.required);
            if (f.step) inp.step = f.step;
            if (f.min) inp.min = f.min;
            if (f.max) inp.max = f.max;
            inp.value = initial != null ? String(initial) : f.kind === "date" ? today : "";
            input = inp;
        }

        input.id = id;
        container.appendChild(input);
    }
}

export function readFields(type: ElementType, prefix: string): Record<string, string | number> {
    const body: Record<string, string | number> = { type };
    for (const f of FIELDS[type]) {
        const el = document.getElementById(`${prefix}-${f.key}`) as HTMLInputElement | null;
        if (!el) continue;
        const val = el.value.trim();
        if (val === "" && !f.required) continue;
        body[f.key] = f.kind === "number" ? Number(val) : val;
    }
    return body;
}

export function renderTree(
    farms: FarmTreeNode[],
    selectedId: number | null,
    onSelect: (id: number) => void
): void {
    const host = $("tree");
    host.innerHTML = "";
    if (farms.length === 0) {
        host.innerHTML = '<div class="empty">No farms yet. Create one above or click "Load Sample Farms".</div>';
        return;
    }

    const build = (nodes: FarmTreeNode[]): HTMLUListElement => {
        const ul = document.createElement("ul");
        for (const n of nodes) {
            const li = document.createElement("li");
            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = n.id === selectedId ? "tree-btn selected" : "tree-btn";

            const left = document.createElement("span");
            const badge = document.createElement("span");
            badge.className = `badge badge-${n.type}`;
            badge.textContent = LABELS[n.type];
            left.append(badge, document.createTextNode(n.name));
            btn.appendChild(left);

            const hint =
                n.attributes.location ??
                (n.attributes.weightKg != null ? `${n.attributes.weightKg} kg` : null) ??
                n.attributes.variety ??
                n.attributes.soilType ??
                (n.attributes.areaHectares != null ? `${n.attributes.areaHectares} ha` : null);
            if (hint != null) {
                const span = document.createElement("span");
                span.className = "muted";
                span.textContent = String(hint);
                btn.appendChild(span);
            }

            btn.onclick = () => onSelect(n.id);
            li.appendChild(btn);
            if (n.children.length > 0) li.appendChild(build(n.children));
            ul.appendChild(li);
        }
        return ul;
    };

    host.appendChild(build(farms));
}

export function renderManage(node: FarmTreeNode | null): void {
    $("manage-empty").classList.toggle("hidden", node !== null);
    $("manage-body").classList.toggle("hidden", node === null);
    if (!node) return;

    $("detail-badge").className = `badge badge-${node.type}`;
    $("detail-badge").textContent = LABELS[node.type];
    $("detail-name").textContent = node.name;

    renderFields($("edit-fields"), node.type, "edit", { name: node.name, ...node.attributes });

    const allowed = ALLOWED_CHILDREN[node.type];
    const addForm = $("add-form");
    if (!allowed || allowed.length === 0) {
        addForm.classList.add("hidden");
        return;
    }

    addForm.classList.remove("hidden");
    const select = $<HTMLSelectElement>("child-type");
    select.innerHTML = "";
    allowed.forEach((t) => {
        const opt = document.createElement("option");
        opt.value = t;
        opt.textContent = LABELS[t];
        select.appendChild(opt);
    });
    renderFields($("add-fields"), allowed[0], "add");
}

function buildCards(s: FarmSummary): Array<[string, string, string]> {
    const out: Array<[string, string, string]> = [];
    if (s.harvestCount > 0 || s.totalHarvestKg > 0)
        out.push(["Total Harvest", `${s.totalHarvestKg.toFixed(2)} kg`, `${s.harvestCount} pick(s)`]);
    if (s.averageQualityScore > 0) {
        const grades = ["A", "B", "C"]
            .filter((g) => (s.gradeBreakdown[g] ?? 0) > 0)
            .map((g) => `${g}: ${s.gradeBreakdown[g]}`)
            .join(" · ");
        out.push(["Avg Quality", `${s.averageQualityScore.toFixed(1)} / 100`, grades]);
    }
    if (s.orchardCount > 0) out.push(["Orchards", String(s.orchardCount), `${s.totalAreaHectares.toFixed(2)} ha`]);
    if (s.sectionCount > 0) out.push(["Sections", String(s.sectionCount), "Orchard blocks"]);
    if (s.treeCount > 0) out.push(["Apple Trees", String(s.treeCount), `Avg ${s.averageTreeAgeYears.toFixed(1)} yrs`]);
    if (s.treatmentCount > 0) out.push(["Treatments", String(s.treatmentCount), `${s.totalTreatmentLiters.toFixed(2)} L`]);
    if (s.maintenanceCount > 0) out.push(["Maintenance", String(s.maintenanceCount), "Tasks logged"]);
    if (s.observationCount > 0) out.push(["Notes", String(s.observationCount), "Field notes"]);
    return out;
}

export async function renderReport(id: number | null, mode: ReportMode): Promise<void> {
    $("reports-empty").classList.toggle("hidden", id !== null);
    $("reports-body").classList.toggle("hidden", id === null);
    if (id === null) return;

    const cardsEl = $("summary-cards");
    const emptyEl = $("summary-empty");
    const rawBox = $("summary-raw-box");

    if (mode === "overview") {
        const summary = await getSummary(id);
        const cards = buildCards(summary);
        rawBox.classList.add("hidden");
        cardsEl.innerHTML = "";
        emptyEl.classList.toggle("hidden", cards.length > 0);
        cardsEl.classList.toggle("hidden", cards.length === 0);

        for (const [label, val, sub] of cards) {
            const div = document.createElement("div");
            div.className = "stat";
            div.innerHTML = `<span class="muted">${label}</span><strong>${val}</strong><span class="muted">${sub}</span>`;
            cardsEl.appendChild(div);
        }
    } else {
        cardsEl.classList.add("hidden");
        emptyEl.classList.add("hidden");
        rawBox.classList.remove("hidden");
        $("summary-raw").textContent = await getSummaryText(id, mode);
    }
}
