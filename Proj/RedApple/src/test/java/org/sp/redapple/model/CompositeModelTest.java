package org.sp.redapple.model;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CompositeModelTest {

    @Test
    void buildsFullFiveLevelHierarchyCleanly() {
        AppleFarm farm = new AppleFarm("RedApple Valley", "Timis");
        Orchard orchard = new Orchard("North Orchard", 6.5);
        Section section = new Section("Row A", "Loam");
        AppleTree tree = new AppleTree("Tree #101", "Red Delicious", 7);

        HarvestRecord harvest = new HarvestRecord("Autumn Pick", 45.2, LocalDate.of(2026, 9, 18));
        TreatmentRecord treatment = new TreatmentRecord("Spring Copper Spray", "Copper Sulfate", 1.25, LocalDate.of(2026, 4, 5));
        MaintenanceRecord maintenance = new MaintenanceRecord("Winter Pruning", "Pruning", "Ion", LocalDate.of(2026, 2, 12));
        QualityGradeRecord quality = new QualityGradeRecord("Batch Q1", QualityGrade.A, 95, LocalDate.of(2026, 9, 19));
        ObservationNote note = new ObservationNote("Canopy Health", "Dense healthy foliage", LocalDate.of(2026, 7, 1));

        farm.add(orchard);
        orchard.add(section);
        section.add(tree);
        tree.add(harvest);
        tree.add(treatment);
        tree.add(maintenance);
        tree.add(quality);
        tree.add(note);

        assertThat(farm.isComposite()).isTrue();
        assertThat(farm.getChildren()).containsExactly(orchard);
        assertThat(orchard.getParent()).isSameAs(farm);
        assertThat(section.getParent()).isSameAs(orchard);
        assertThat(tree.getParent()).isSameAs(section);
        assertThat(tree.getChildren()).containsExactly(harvest, treatment, maintenance, quality, note);
        assertThat(tree.get(0)).isSameAs(harvest);
        assertThat(harvest.isComposite()).isFalse();
        assertThat(harvest.getChildren()).isEmpty();
    }

    @Test
    void rejectsInvalidChildTypesAtEveryHierarchyLevel() {
        AppleFarm farm = new AppleFarm("Farm", "Arad");
        Orchard orchard = new Orchard("Orchard", 3.0);
        Section section = new Section("Section", "Clay");
        AppleTree tree = new AppleTree("Tree 1", "Golden Delicious", 5);
        AppleTree anotherTree = new AppleTree("Tree 2", "Ionatan", 4);
        HarvestRecord harvest = new HarvestRecord("Pick", 20.0, LocalDate.now());

        assertThatThrownBy(() -> farm.add(section))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> farm.add(harvest))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> orchard.add(tree))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> section.add(orchard))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tree.add(anotherTree))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void enforcesSingleParentOwnershipAndAllowsReattachAfterRemove() {
        Section sectionA = new Section("Section A", "Loam");
        Section sectionB = new Section("Section B", "Sandy");
        AppleTree tree = new AppleTree("Tree 1", "Fuji", 3);

        sectionA.add(tree);
        assertThatThrownBy(() -> sectionB.add(tree))
            .isInstanceOf(IllegalStateException.class);

        sectionA.remove(tree);
        assertThat(tree.getParent()).isNull();
        assertThat(sectionA.getChildren()).isEmpty();

        sectionB.add(tree);
        assertThat(tree.getParent()).isSameAs(sectionB);
        assertThat(sectionB.getChildren()).containsExactly(tree);
    }

    @Test
    void leafOperationsThrowUnsupportedOperationException() {
        ObservationNote note = new ObservationNote("Pest Check", "No signs of pests", LocalDate.now());
        HarvestRecord harvest = new HarvestRecord("Pick", 12.0, LocalDate.now());

        assertThatThrownBy(() -> note.add(harvest)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> note.remove(harvest)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> note.get(0)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void childrenListIsUnmodifiable() {
        AppleFarm farm = new AppleFarm("Farm", "Bihor");
        Orchard orchard = new Orchard("Orchard", 2.5);

        assertThatThrownBy(() -> farm.getChildren().add(orchard))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void validatesDomainConstraints() {
        assertThatThrownBy(() -> new AppleFarm("   ", "Bihor"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Orchard("North", -1.0))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AppleTree("Tree", "Gala", -2))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new HarvestRecord("Pick", -5.0, LocalDate.now()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TreatmentRecord("Spray", "Sulfur", -0.5, LocalDate.now()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new QualityGradeRecord("Grade", QualityGrade.A, 105, LocalDate.now()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deserializesPolymorphicFarmElementsFromJson() {
        JsonMapper mapper = JsonMapper.builder().build();

        String treeJson = """
            {"type":"TREE","name":"Tree #7","variety":"Honeycrisp","ageYears":4}
            """;
        BaseFarmElement treeElement = mapper.readValue(treeJson, BaseFarmElement.class);
        assertThat(treeElement).isInstanceOf(AppleTree.class);
        AppleTree tree = (AppleTree) treeElement;
        assertThat(tree.getName()).isEqualTo("Tree #7");
        assertThat(tree.getVariety()).isEqualTo("Honeycrisp");
        assertThat(tree.getAgeYears()).isEqualTo(4);
        assertThat(tree.getElementType()).isEqualTo(ElementType.TREE);

        String harvestJson = """
            {"type":"HARVEST","name":"Oct Pick","weightKg":33.5,"recordedDate":"2026-10-02"}
            """;
        BaseFarmElement harvestElement = mapper.readValue(harvestJson, BaseFarmElement.class);
        assertThat(harvestElement).isInstanceOf(HarvestRecord.class);
        HarvestRecord harvest = (HarvestRecord) harvestElement;
        assertThat(harvest.getWeightKg()).isEqualTo(33.5);
        assertThat(harvest.getRecordedDate()).isEqualTo(LocalDate.of(2026, 10, 2));
    }
}
