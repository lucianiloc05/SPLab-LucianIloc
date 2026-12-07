package org.sp.redapple.strategy;

import org.sp.redapple.model.QualityGrade;
import org.sp.redapple.visitor.FarmSummary;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class PlainTextSummaryStrategy implements SummaryFormatStrategy {

    @Override
    public String formatKey() {
        return "text";
    }

    @Override
    public String mediaType() {
        return MediaType.TEXT_PLAIN_VALUE;
    }

    @Override
    public String format(FarmSummary summary) {
        int gradeA = summary.gradeBreakdown().getOrDefault(QualityGrade.A, 0);
        int gradeB = summary.gradeBreakdown().getOrDefault(QualityGrade.B, 0);
        int gradeC = summary.gradeBreakdown().getOrDefault(QualityGrade.C, 0);

        return String.format(
            Locale.US,
            """
            === RedApple Summary: %s (%s) ===
            Orchards:           %d (total area: %.2f ha)
            Sections:           %d
            Apple Trees:        %d (avg age: %.2f yrs)
            Total Harvest:      %.2f kg (%d picks)
            Treatments:         %d (total dosage: %.2f L)
            Maintenance Logs:   %d
            Observation Notes:  %d
            Avg Quality Score:  %.2f (A=%d, B=%d, C=%d)
            """,
            summary.rootName(),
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
    }
}
