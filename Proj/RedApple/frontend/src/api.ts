import { AsyncJobStatus, FarmSummary, FarmTreeNode } from "./types.js";

async function req<T>(url: string, init?: RequestInit): Promise<T> {
    const res = await fetch(url, init);
    if (!res.ok) {
        let msg = `Request failed (${res.status})`;
        try {
            const err = (await res.json()) as { error?: string };
            if (err.error) msg = err.error;
        } catch {
            // keep default status message
        }
        throw new Error(msg);
    }
    return res.status === 204 ? (undefined as T) : ((await res.json()) as T);
}

const jsonInit = (method: string, body: object): RequestInit => ({
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
});

export const getFarms = (): Promise<FarmTreeNode[]> => req("/api/farms");
export const getElement = (id: number): Promise<FarmTreeNode> => req(`/api/elements/${id}`);
export const createFarm = (name: string, location: string): Promise<{ id: number; name: string }> =>
    req("/api/farms", jsonInit("POST", { type: "FARM", name, location }));
export const addChild = (parentId: number, payload: object): Promise<{ id: number; name: string }> =>
    req(`/api/elements/${parentId}/children`, jsonInit("POST", payload));
export const editElement = (id: number, payload: object): Promise<FarmTreeNode> =>
    req(`/api/elements/${id}`, jsonInit("PUT", payload));
export const deleteElement = (id: number): Promise<void> =>
    req(`/api/elements/${id}`, { method: "DELETE" });
export const getSummary = (id: number): Promise<FarmSummary> =>
    req(`/api/elements/${id}/summary?format=json`);
export const seedDemo = (): Promise<{ message: string }> =>
    req("/api/dev/seed", { method: "POST" });

export async function getSummaryText(id: number, format: "json" | "text" | "csv"): Promise<string> {
    const res = await fetch(`/api/elements/${id}/summary?format=${format}`);
    if (!res.ok) throw new Error(`Could not load report (${res.status})`);
    return res.text();
}

export async function exportCsvFile(id: number): Promise<string> {
    const job = await req<AsyncJobStatus>(`/api/elements/${id}/summary/async?format=csv`, { method: "POST" });
    for (let i = 0; i < 20; i++) {
        await new Promise<void>((r) => window.setTimeout(r, 250));
        const status = await req<AsyncJobStatus>(`/api/jobs/${job.jobId}`);
        if (status.state === "COMPLETED" && status.result) return status.result.body;
        if (status.state === "FAILED") throw new Error(status.error ?? "Export failed");
    }
    throw new Error("Export timed out.");
}
