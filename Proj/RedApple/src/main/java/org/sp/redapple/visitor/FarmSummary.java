package org.sp.redapple.visitor;

import org.sp.redapple.model.ElementType;
import org.sp.redapple.model.QualityGrade;

import java.util.Map;

/**
 * Immutable summary projection produced by {@link FarmSummaryVisitor}.
 */
public record FarmSummary(
    Long rootId,
    String rootName,
    ElementType rootType,
    int orchardCount,
    int sectionCount,
    int treeCount,
    double totalAreaHectares,
    double averageTreeAgeYears,
    double totalHarvestKg,
    int harvestCount,
    int treatmentCount,
    double totalTreatmentLiters,
    int maintenanceCount,
    int observationCount,
    double averageQualityScore,
    Map<QualityGrade, Integer> gradeBreakdown
) {}
