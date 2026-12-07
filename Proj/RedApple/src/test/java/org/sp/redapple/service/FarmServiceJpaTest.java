package org.sp.redapple.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.AppleTree;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.model.ElementType;
import org.sp.redapple.model.HarvestRecord;
import org.sp.redapple.model.MaintenanceRecord;
import org.sp.redapple.model.ObservationNote;
import org.sp.redapple.model.Orchard;
import org.sp.redapple.model.QualityGrade;
import org.sp.redapple.model.QualityGradeRecord;
import org.sp.redapple.model.Section;
import org.sp.redapple.model.TreatmentRecord;
import org.sp.redapple.repository.AppleFarmRepository;
import org.sp.redapple.repository.FarmElementRepository;
import org.sp.redapple.strategy.FormattedSummary;
import org.sp.redapple.visitor.FarmSummary;
import org.sp.redapple.visitor.FarmTreeNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class FarmServiceJpaTest {

    @Autowired
    private FarmService farmService;

    @Autowired
    private FarmSummaryService farmSummaryService;

    @Autowired
    private AppleFarmRepository appleFarmRepository;

    @Autowired
    private FarmElementRepository farmElementRepository;

    @BeforeEach
    void cleanDatabase() {
        appleFarmRepository.deleteAll();
        farmElementRepository.deleteAll();
    }

    @Test
    void persistsAndTraversesFullHierarchyWithViewAndSummary() {
        AppleFarm farm = farmService.createFarm(new AppleFarm("RedApple Estate", "Bihor"));
        BaseFarmElement orchard = farmService.addChild(farm.getId(), new Orchard("West Orchard", 4.5));
        BaseFarmElement section = farmService.addChild(orchard.getId(), new Section("Row 1", "Loam"));
        BaseFarmElement tree = farmService.addChild(section.getId(), new AppleTree("Tree #1", "Ionatan", 8));

        farmService.addChild(tree.getId(), new HarvestRecord("Autumn Pick", 52.5, LocalDate.of(2026, 9, 20)));
        farmService.addChild(tree.getId(), new TreatmentRecord("Spring Spray", "Copper", 1.2, LocalDate.of(2026, 4, 10)));
        farmService.addChild(tree.getId(), new MaintenanceRecord("Winter Prune", "Pruning", "Ana", LocalDate.of(2026, 2, 15)));
        farmService.addChild(tree.getId(), new QualityGradeRecord("Grade Q1", QualityGrade.A, 94, LocalDate.of(2026, 9, 21)));
        farmService.addChild(tree.getId(), new ObservationNote("Health Note", "Strong canopy", LocalDate.of(2026, 7, 5)));

        List<FarmTreeNode> farms = farmService.listFarms();
        assertThat(farms).hasSize(1);

        FarmTreeNode view = farmService.viewElement(farm.getId());
        assertThat(view.type()).isEqualTo(ElementType.FARM);
        assertThat(view.children()).hasSize(1);
        assertThat(view.children().get(0).children().get(0).children().get(0).children()).hasSize(5);

        FarmSummary summary = farmSummaryService.summarizeElement(farm.getId());
        assertThat(summary.orchardCount()).isEqualTo(1);
        assertThat(summary.sectionCount()).isEqualTo(1);
        assertThat(summary.treeCount()).isEqualTo(1);
        assertThat(summary.totalAreaHectares()).isEqualTo(4.5);
        assertThat(summary.averageTreeAgeYears()).isEqualTo(8.0);
        assertThat(summary.totalHarvestKg()).isEqualTo(52.5);
        assertThat(summary.treatmentCount()).isEqualTo(1);
        assertThat(summary.totalTreatmentLiters()).isEqualTo(1.2);
        assertThat(summary.maintenanceCount()).isEqualTo(1);
        assertThat(summary.observationCount()).isEqualTo(1);
        assertThat(summary.averageQualityScore()).isEqualTo(94.0);
        assertThat(summary.gradeBreakdown()).containsEntry(QualityGrade.A, 1);

        FormattedSummary csvSummary = farmSummaryService.formatSummary(farm.getId(), "csv");
        assertThat(csvSummary.mediaType()).isEqualTo("text/csv");
        assertThat(csvSummary.body()).contains("\"RedApple Estate\"").contains("52.50");
    }

    @Test
    void deletesChildSubtreeAndOrphansCleanly() {
        AppleFarm farm = farmService.createFarm(new AppleFarm("Hilltop Farm", "Timis"));
        BaseFarmElement orchard = farmService.addChild(farm.getId(), new Orchard("East Orchard", 3.0));
        BaseFarmElement section = farmService.addChild(orchard.getId(), new Section("Row A", "Clay"));
        BaseFarmElement tree = farmService.addChild(section.getId(), new AppleTree("Tree #9", "Fuji", 5));
        farmService.addChild(tree.getId(), new HarvestRecord("Pick", 20.0, LocalDate.now()));

        farmService.deleteElement(section.getId());

        assertThat(farmElementRepository.findById(section.getId())).isEmpty();
        assertThat(farmElementRepository.findById(tree.getId())).isEmpty();
        assertThat(farmService.viewElement(orchard.getId()).children()).isEmpty();

        farmService.deleteElement(farm.getId());
        assertThat(farmService.listFarms()).isEmpty();
    }

    @Test
    void rejectsInvalidChildAdditionsAndMissingElements() {
        AppleFarm farm = farmService.createFarm(new AppleFarm("Validation Farm", "Arad"));

        assertThatThrownBy(() -> farmService.addChild(farm.getId(), new Section("Wrong Level", "Sandy")))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> farmService.viewElement(99999L))
            .isInstanceOf(NoSuchElementException.class);
    }
}
