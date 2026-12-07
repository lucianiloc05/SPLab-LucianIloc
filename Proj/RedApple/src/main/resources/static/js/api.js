async function req(url, init) {
    const res = await fetch(url, init);
    if (!res.ok) {
        let msg = `Request failed (${res.status})`;
        try {
            const err = (await res.json());
            if (err.error)
                msg = err.error;
        }
        catch {
            // keep default status message
        }
        throw new Error(msg);
    }
    return res.status === 204 ? undefined : (await res.json());
}
const jsonInit = (method, body) => ({
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
});
export const getFarms = () => req("/api/farms");
export const getElement = (id) => req(`/api/elements/${id}`);
export const createFarm = (name, location) => req("/api/farms", jsonInit("POST", { type: "FARM", name, location }));
export const addChild = (parentId, payload) => req(`/api/elements/${parentId}/children`, jsonInit("POST", payload));
export const editElement = (id, payload) => req(`/api/elements/${id}`, jsonInit("PUT", payload));
export const deleteElement = (id) => req(`/api/elements/${id}`, { method: "DELETE" });
export const getSummary = (id) => req(`/api/elements/${id}/summary?format=json`);
export const seedDemo = () => req("/api/dev/seed", { method: "POST" });
export async function getSummaryText(id, format) {
    const res = await fetch(`/api/elements/${id}/summary?format=${format}`);
    if (!res.ok)
        throw new Error(`Could not load report (${res.status})`);
    return res.text();
}
export async function exportCsvFile(id) {
    const job = await req(`/api/elements/${id}/summary/async?format=csv`, { method: "POST" });
    for (let i = 0; i < 20; i++) {
        await new Promise((r) => window.setTimeout(r, 250));
        const status = await req(`/api/jobs/${job.jobId}`);
        if (status.state === "COMPLETED" && status.result)
            return status.result.body;
        if (status.state === "FAILED")
            throw new Error(status.error ?? "Export failed");
    }
    throw new Error("Export timed out.");
}
