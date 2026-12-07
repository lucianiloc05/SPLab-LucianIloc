package org.sp.redapple.strategy;

import org.sp.redapple.model.QualityGrade;
import org.sp.redapple.visitor.FarmSummary;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class CsvSummaryStrategy implements SummaryFormatStrategy {

    private static final String HEADER =
        "rootId,rootName,rootType,orchards,totalAreaHectares,sections,trees,avgTreeAgeYears,"
            + "totalHarvestKg,harvestCount,treatmentCount,totalTreatmentLiters,"
            + "maintenanceCount,observationCount,avgQualityScore,gradeA,gradeB,gradeC";

    @Override
    public String formatKey() {
        return "csv";
    }

    @Override
    public String mediaType() {
        return "text/csv";
    }

    @Override
    public String format(FarmSummary summary) {
        int gradeA = summary.gradeBreakdown().getOrDefault(QualityGrade.A, 0);
        int gradeB = summary.gradeBreakdown().getOrDefault(QualityGrade.B, 0);
        int gradeC = summary.gradeBreakdown().getOrDefault(QualityGrade.C, 0);

        String row = String.format(
            Locale.US,
            "%s,%s,%s,%d,%.2f,%d,%d,%.2f,%.2f,%d,%d,%.2f,%d,%d,%.2f,%d,%d,%d",
            summary.rootId() == null ? "" : summary.rootId().toString(),
            quoteCsv(summary.rootName()),
            summary.rootType(),
            summary.orchardCount(),
            summary.totalAreaHectares(),
            summary.sectionCount(),
            summary.treeCount(),
            summary.averageTreeAgeYears(),
            summary.totalHarvestKg(),
            summary.harvestCount(),
            summary.treatmentCount(),
            summary.totalTreatmentLiters(),
            summary.maintenanceCount(),
            summary.observationCount(),
            summary.averageQualityScore(),
            gradeA,
            gradeB,
            gradeC
        );
        return HEADER + "\n" + row + "\n";
    }

    private static String quoteCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
