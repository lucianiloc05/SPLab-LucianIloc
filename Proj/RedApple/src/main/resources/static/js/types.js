export const LABELS = {
    FARM: "Apple Farm",
    ORCHARD: "Orchard",
    SECTION: "Section",
    TREE: "Apple Tree",
    HARVEST: "Harvest",
    TREATMENT: "Treatment",
    MAINTENANCE: "Maintenance",
    QUALITY_GRADE: "Quality Grade",
    OBSERVATION: "Note"
};
export const ALLOWED_CHILDREN = {
    FARM: ["ORCHARD"],
    ORCHARD: ["SECTION"],
    SECTION: ["TREE"],
    TREE: ["HARVEST", "TREATMENT", "MAINTENANCE", "QUALITY_GRADE", "OBSERVATION"]
};
export const FIELDS = {
    FARM: [
        { key: "name", label: "Farm Name", kind: "text", required: true },
        { key: "location", label: "Location", kind: "text", required: true }
    ],
    ORCHARD: [
        { key: "name", label: "Orchard Name", kind: "text", required: true },
        { key: "areaHectares", label: "Area (ha)", kind: "number", required: true, step: "0.1", min: "0" }
    ],
    SECTION: [
        { key: "name", label: "Section Name", kind: "text", required: true },
        { key: "soilType", label: "Soil Type", kind: "text", required: true }
    ],
    TREE: [
        { key: "name", label: "Tree Name", kind: "text", required: true },
        { key: "variety", label: "Variety", kind: "text", required: true },
        { key: "ageYears", label: "Age (years)", kind: "number", required: true, step: "1", min: "0" }
    ],
    HARVEST: [
        { key: "name", label: "Label", kind: "text", required: true },
        { key: "weightKg", label: "Weight (kg)", kind: "number", required: true, step: "0.1", min: "0" },
        { key: "recordedDate", label: "Date", kind: "date", required: true }
    ],
    TREATMENT: [
        { key: "name", label: "Label", kind: "text", required: true },
        { key: "substance", label: "Substance", kind: "text", required: true },
        { key: "dosageLiters", label: "Dosage (L)", kind: "number", required: true, step: "0.1", min: "0" },
        { key: "recordedDate", label: "Date", kind: "date", required: true }
    ],
    MAINTENANCE: [
        { key: "name", label: "Task", kind: "text", required: true },
        { key: "actionType", label: "Activity", kind: "text", required: true },
        { key: "performedBy", label: "Performed By", kind: "text" },
        { key: "recordedDate", label: "Date", kind: "date", required: true }
    ],
    QUALITY_GRADE: [
        { key: "name", label: "Batch", kind: "text", required: true },
        { key: "grade", label: "Grade", kind: "select", required: true, options: ["A", "B", "C"] },
        { key: "score", label: "Score (0-100)", kind: "number", required: true, step: "1", min: "0", max: "100" },
        { key: "recordedDate", label: "Date", kind: "date", required: true }
    ],
    OBSERVATION: [
        { key: "name", label: "Title", kind: "text", required: true },
        { key: "content", label: "Notes", kind: "textarea", required: true },
        { key: "recordedDate", label: "Date", kind: "date", required: true }
    ]
};
