package org.sp.redapple.visitor;

import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.AppleTree;
import org.sp.redapple.model.ElementType;
import org.sp.redapple.model.FarmContainer;
import org.sp.redapple.model.FarmElement;
import org.sp.redapple.model.HarvestRecord;
import org.sp.redapple.model.MaintenanceRecord;
import org.sp.redapple.model.ObservationNote;
import org.sp.redapple.model.Orchard;
import org.sp.redapple.model.QualityGrade;
import org.sp.redapple.model.QualityGradeRecord;
import org.sp.redapple.model.Section;
import org.sp.redapple.model.TreatmentRecord;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Concrete Visitor implementing the {@code <summary>} operation over any
 * node or subtree in the farm hierarchy.
 */
public class FarmSummaryVisitor implements FarmVisitor {

    private Long rootId;
    private String rootName;
    private ElementType rootType;

    private int orchardCount;
    private int sectionCount;
    private int treeCount;
    private double totalAreaHectares;
    private int totalTreeAgeYears;
    private double totalHarvestKg;
    private int harvestCount;
    private int treatmentCount;
    private double totalTreatmentLiters;
    private int maintenanceCount;
    private int observationCount;
    private int qualityRecordCount;
    private int totalQualityScore;
    private final Map<QualityGrade, Integer> gradeBreakdown = new EnumMap<>(QualityGrade.class);

    public FarmSummaryVisitor() {
        for (QualityGrade grade : QualityGrade.values()) {
            gradeBreakdown.put(grade, 0);
        }
    }

    private void captureRoot(FarmElement element) {
        if (rootName == null) {
            this.rootId = element.getId();
            this.rootName = element.getName();
            this.rootType = element.getElementType();
        }
    }

    private void traverseChildren(FarmContainer container) {
        for (FarmElement child : container.getChildren()) {
            child.accept(this);
        }
    }

    @Override
    public void visit(AppleFarm farm) {
        captureRoot(farm);
        traverseChildren(farm);
    }

    @Override
    public void visit(Orchard orchard) {
        captureRoot(orchard);
        orchardCount++;
        totalAreaHectares += orchard.getAreaHectares();
        traverseChildren(orchard);
    }

    @Override
    public void visit(Section section) {
        captureRoot(section);
        sectionCount++;
        traverseChildren(section);
    }

    @Override
    public void visit(AppleTree tree) {
        captureRoot(tree);
        treeCount++;
        totalTreeAgeYears += tree.getAgeYears();
        traverseChildren(tree);
    }

    @Override
    public void visit(HarvestRecord harvest) {
        captureRoot(harvest);
        harvestCount++;
        totalHarvestKg += harvest.getWeightKg();
    }

    @Override
    public void visit(TreatmentRecord treatment) {
        captureRoot(treatment);
        treatmentCount++;
        totalTreatmentLiters += treatment.getDosageLiters();
    }

    @Override
    public void visit(MaintenanceRecord maintenance) {
        captureRoot(maintenance);
        maintenanceCount++;
    }

    @Override
    public void visit(QualityGradeRecord qualityGrade) {
        captureRoot(qualityGrade);
        qualityRecordCount++;
        totalQualityScore += qualityGrade.getScore();
        if (qualityGrade.getGrade() != null) {
            gradeBreakdown.merge(qualityGrade.getGrade(), 1, Integer::sum);
        }
    }

    @Override
    public void visit(ObservationNote observation) {
        captureRoot(observation);
        observationCount++;
    }

    public FarmSummary buildSummary() {
        double avgAge = treeCount == 0 ? 0.0 : round2((double) totalTreeAgeYears / treeCount);
        double avgScore = qualityRecordCount == 0 ? 0.0 : round2((double) totalQualityScore / qualityRecordCount);
        return new FarmSummary(
            rootId,
            rootName,
            rootType,
            orchardCount,
            sectionCount,
            treeCount,
            round2(totalAreaHectares),
            avgAge,
            round2(totalHarvestKg),
            harvestCount,
            treatmentCount,
            round2(totalTreatmentLiters),
            maintenanceCount,
            observationCount,
            avgScore,
            Collections.unmodifiableMap(new EnumMap<>(gradeBreakdown))
        );
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
