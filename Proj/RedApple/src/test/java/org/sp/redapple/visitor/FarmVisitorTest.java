package org.sp.redapple.visitor;

import org.junit.jupiter.api.Test;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.AppleTree;
import org.sp.redapple.model.ElementType;
import org.sp.redapple.model.HarvestRecord;
import org.sp.redapple.model.MaintenanceRecord;
import org.sp.redapple.model.ObservationNote;
import org.sp.redapple.model.Orchard;
import org.sp.redapple.model.QualityGrade;
import org.sp.redapple.model.QualityGradeRecord;
import org.sp.redapple.model.Section;
import org.sp.redapple.model.TreatmentRecord;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FarmVisitorTest {

    private AppleFarm buildSampleFarm() {
        AppleFarm farm = new AppleFarm("RedApple Valley", "Timis");
        farm.setId(1L);

        Orchard north = new Orchard("North Orchard", 5.5);
        north.setId(2L);
        Orchard south = new Orchard("South Orchard", 3.25);
        south.setId(3L);

        Section rowA = new Section("Row A", "Loam");
        rowA.setId(4L);
        Section rowB = new Section("Row B", "Clay");
        rowB.setId(5L);

        AppleTree tree1 = new AppleTree("Tree #1", "Red Delicious", 6);
        tree1.setId(6L);
        tree1.add(new HarvestRecord("Sept Pick", 42.5, LocalDate.of(2026, 9, 15)));
        tree1.add(new HarvestRecord("Oct Pick", 18.25, LocalDate.of(2026, 10, 3)));
        tree1.add(new TreatmentRecord("Copper Spray", "Copper Sulfate", 1.5, LocalDate.of(2026, 4, 10)));
        tree1.add(new MaintenanceRecord("Winter Prune", "Pruning", "Ion", LocalDate.of(2026, 2, 14)));
        tree1.add(new QualityGradeRecord("Batch Q1", QualityGrade.A, 96, LocalDate.of(2026, 9, 16)));
        tree1.add(new ObservationNote("Foliage Check", "Vigorous shoots", LocalDate.of(2026, 6, 20)));

        AppleTree tree2 = new AppleTree("Tree #2", "Golden Delicious", 9);
        tree2.setId(7L);
        tree2.add(new HarvestRecord("Late Pick", 30.0, LocalDate.of(2026, 10, 8)));
        tree2.add(new QualityGradeRecord("Batch Q2", QualityGrade.B, 82, LocalDate.of(2026, 10, 9)));

        rowA.add(tree1);
        rowB.add(tree2);
        north.add(rowA);
        south.add(rowB);
        farm.add(north);
        farm.add(south);
        return farm;
    }

    @Test
    void summaryVisitorAggregatesFullFarmMetrics() {
        AppleFarm farm = buildSampleFarm();

        FarmSummaryVisitor visitor = new FarmSummaryVisitor();
        farm.accept(visitor);
        FarmSummary summary = visitor.buildSummary();

        assertThat(summary.rootId()).isEqualTo(1L);
        assertThat(summary.rootName()).isEqualTo("RedApple Valley");
        assertThat(summary.rootType()).isEqualTo(ElementType.FARM);
        assertThat(summary.orchardCount()).isEqualTo(2);
        assertThat(summary.sectionCount()).isEqualTo(2);
        assertThat(summary.treeCount()).isEqualTo(2);
        assertThat(summary.totalAreaHectares()).isEqualTo(8.75);
        assertThat(summary.averageTreeAgeYears()).isEqualTo(7.5);
        assertThat(summary.harvestCount()).isEqualTo(3);
        assertThat(summary.totalHarvestKg()).isEqualTo(90.75);
        assertThat(summary.treatmentCount()).isEqualTo(1);
        assertThat(summary.totalTreatmentLiters()).isEqualTo(1.5);
        assertThat(summary.maintenanceCount()).isEqualTo(1);
        assertThat(summary.observationCount()).isEqualTo(1);
        assertThat(summary.averageQualityScore()).isEqualTo(89.0);
        assertThat(summary.gradeBreakdown())
            .containsEntry(QualityGrade.A, 1)
            .containsEntry(QualityGrade.B, 1)
            .containsEntry(QualityGrade.C, 0);
    }

    @Test
    void summaryVisitorWorksOnSingleTreeSubtree() {
        AppleFarm farm = buildSampleFarm();
        AppleTree tree1 = (AppleTree) farm.get(0).get(0).get(0);

        FarmSummaryVisitor visitor = new FarmSummaryVisitor();
        tree1.accept(visitor);
        FarmSummary summary = visitor.buildSummary();

        assertThat(summary.rootType()).isEqualTo(ElementType.TREE);
        assertThat(summary.rootName()).isEqualTo("Tree #1");
        assertThat(summary.orchardCount()).isZero();
        assertThat(summary.sectionCount()).isZero();
        assertThat(summary.treeCount()).isEqualTo(1);
        assertThat(summary.averageTreeAgeYears()).isEqualTo(6.0);
        assertThat(summary.totalHarvestKg()).isEqualTo(60.75);
        assertThat(summary.averageQualityScore()).isEqualTo(96.0);
    }

    @Test
    void viewVisitorBuildsStructuredTreeAndIndentedText() {
        AppleFarm farm = buildSampleFarm();

        FarmViewVisitor visitor = new FarmViewVisitor();
        farm.accept(visitor);
        FarmTreeNode root = visitor.getRootNode();

        assertThat(root.id()).isEqualTo(1L);
        assertThat(root.type()).isEqualTo(ElementType.FARM);
        assertThat(root.attributes()).containsEntry("location", "Timis");
        assertThat(root.children()).hasSize(2);

        FarmTreeNode tree1Node = root.children().get(0).children().get(0).children().get(0);
        assertThat(tree1Node.type()).isEqualTo(ElementType.TREE);
        assertThat(tree1Node.attributes())
            .containsEntry("variety", "Red Delicious")
            .containsEntry("ageYears", 6);
        assertThat(tree1Node.children()).hasSize(6);

        String rendered = visitor.renderIndentedText();
        assertThat(rendered)
            .contains("[FARM] RedApple Valley")
            .contains("  [ORCHARD] North Orchard")
            .contains("      [TREE] Tree #1")
            .contains("        [HARVEST] Sept Pick");
    }
}
