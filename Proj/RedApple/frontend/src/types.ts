export type ElementType =
    | "FARM"
    | "ORCHARD"
    | "SECTION"
    | "TREE"
    | "HARVEST"
    | "TREATMENT"
    | "MAINTENANCE"
    | "QUALITY_GRADE"
    | "OBSERVATION";

export type TabName = "orchards" | "manage" | "reports";
export type ReportMode = "overview" | "json" | "text" | "csv";

export interface FarmTreeNode {
    id: number;
    type: ElementType;
    name: string;
    attributes: Record<string, string | number | null>;
    children: FarmTreeNode[];
}

export interface FarmSummary {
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

export interface FarmEvent {
    action: "FARM_CREATED" | "ELEMENT_ADDED" | "ELEMENT_UPDATED" | "ELEMENT_DELETED";
    elementType: ElementType;
    elementName: string;
    timestamp: string;
}

export interface AsyncJobStatus {
    jobId: string;
    state: "PENDING" | "RUNNING" | "COMPLETED" | "FAILED";
    result: { mediaType: string; body: string } | null;
    error: string | null;
}

export interface FieldSpec {
    key: string;
    label: string;
    kind: "text" | "number" | "date" | "select" | "textarea";
    required?: boolean;
    step?: string;
    min?: string;
    max?: string;
    options?: string[];
}

export const LABELS: Record<ElementType, string> = {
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

export const ALLOWED_CHILDREN: Partial<Record<ElementType, ElementType[]>> = {
    FARM: ["ORCHARD"],
    ORCHARD: ["SECTION"],
    SECTION: ["TREE"],
    TREE: ["HARVEST", "TREATMENT", "MAINTENANCE", "QUALITY_GRADE", "OBSERVATION"]
};

export const FIELDS: Record<ElementType, FieldSpec[]> = {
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
