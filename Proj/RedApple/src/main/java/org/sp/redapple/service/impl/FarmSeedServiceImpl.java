package org.sp.redapple.service.impl;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.AppleTree;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.model.HarvestRecord;
import org.sp.redapple.model.MaintenanceRecord;
import org.sp.redapple.model.ObservationNote;
import org.sp.redapple.model.Orchard;
import org.sp.redapple.model.QualityGrade;
import org.sp.redapple.model.QualityGradeRecord;
import org.sp.redapple.model.Section;
import org.sp.redapple.model.TreatmentRecord;
import org.sp.redapple.observer.FarmEvent;
import org.sp.redapple.observer.FarmEventAction;
import org.sp.redapple.observer.FarmSubject;
import org.sp.redapple.repository.AppleFarmRepository;
import org.sp.redapple.repository.FarmElementRepository;
import org.sp.redapple.service.FarmSeedService;
import org.sp.redapple.service.FarmService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FarmSeedServiceImpl implements FarmSeedService {

    private final FarmService farmService;
    private final AppleFarmRepository appleFarmRepository;
    private final FarmElementRepository farmElementRepository;
    private final FarmSubject farmSubject;

    @Override
    @Transactional
    public SeedResult seedDemoData(boolean force) {
        long existingCount = appleFarmRepository.count();
        if (existingCount > 0 && !force) {
            return new SeedResult(
                false,
                "Database already contains " + existingCount + " farm(s). Pass ?force=true to seed additional demo farms.",
                0,
                List.of()
            );
        }

        AppleFarm farm1 = seedLivadaSoarelui();
        AppleFarm farm2 = seedRedAppleHighland();

        farmSubject.notifyObservers(FarmEvent.of(FarmEventAction.FARM_CREATED, farm1, null));
        farmSubject.notifyObservers(FarmEvent.of(FarmEventAction.FARM_CREATED, farm2, null));

        return new SeedResult(
            true,
            "Seeded 2 demo apple farms with orchards, sections, trees, and full tree records.",
            2,
            List.of(farm1.getId(), farm2.getId())
        );
    }

    @Override
    @Transactional
    public void clearAllData() {
        appleFarmRepository.deleteAll();
        farmElementRepository.deleteAll();
    }

    private AppleFarm seedLivadaSoarelui() {
        AppleFarm farm = farmService.createFarm(new AppleFarm("Livada Soarelui", "Bihor"));

        BaseFarmElement northSlope = farmService.addChild(farm.getId(), new Orchard("North Slope", 4.8));
        BaseFarmElement rowA = farmService.addChild(northSlope.getId(), new Section("Row A", "Loam"));

        BaseFarmElement tree101 = farmService.addChild(rowA.getId(), new AppleTree("Tree #101", "Red Delicious", 7));
        farmService.addChild(tree101.getId(), new HarvestRecord("Early Sept Pick", 44.5, LocalDate.of(2026, 9, 10)));
        farmService.addChild(tree101.getId(), new HarvestRecord("Late Sept Pick", 21.0, LocalDate.of(2026, 9, 28)));
        farmService.addChild(tree101.getId(), new TreatmentRecord("Spring Copper Spray", "Copper Sulfate", 1.5, LocalDate.of(2026, 4, 6)));
        farmService.addChild(tree101.getId(), new MaintenanceRecord("Winter Prune", "Pruning", "Ion Popescu", LocalDate.of(2026, 2, 14)));
        farmService.addChild(tree101.getId(), new QualityGradeRecord("Batch Q1", QualityGrade.A, 95, LocalDate.of(2026, 9, 11)));
        farmService.addChild(tree101.getId(), new ObservationNote("Canopy Inspection", "Strong fruit set, zero pest signs.", LocalDate.of(2026, 7, 2)));

        BaseFarmElement tree102 = farmService.addChild(rowA.getId(), new AppleTree("Tree #102", "Golden Delicious", 5));
        farmService.addChild(tree102.getId(), new HarvestRecord("Main Autumn Pick", 36.2, LocalDate.of(2026, 9, 22)));
        farmService.addChild(tree102.getId(), new TreatmentRecord("Summer Fungicide", "Wettable Sulfur", 1.1, LocalDate.of(2026, 6, 12)));
        farmService.addChild(tree102.getId(), new MaintenanceRecord("Drip Line Check", "Irrigation", "Ana Ionescu", LocalDate.of(2026, 5, 19)));
        farmService.addChild(tree102.getId(), new QualityGradeRecord("Batch Q2", QualityGrade.B, 84, LocalDate.of(2026, 9, 23)));

        BaseFarmElement rowB = farmService.addChild(northSlope.getId(), new Section("Row B", "Clay-Loam"));
        BaseFarmElement tree201 = farmService.addChild(rowB.getId(), new AppleTree("Tree #201", "Honeycrisp", 4));
        farmService.addChild(tree201.getId(), new HarvestRecord("First Full Harvest", 28.8, LocalDate.of(2026, 9, 17)));
        farmService.addChild(tree201.getId(), new QualityGradeRecord("Premium Crate", QualityGrade.A, 97, LocalDate.of(2026, 9, 18)));
        farmService.addChild(tree201.getId(), new ObservationNote("Sugar Test", "High brix reading before harvest.", LocalDate.of(2026, 9, 12)));

        BaseFarmElement southMeadow = farmService.addChild(farm.getId(), new Orchard("South Meadow", 3.2));
        BaseFarmElement rowC = farmService.addChild(southMeadow.getId(), new Section("Row C", "Sandy Loam"));
        BaseFarmElement tree301 = farmService.addChild(rowC.getId(), new AppleTree("Tree #301", "Ionatan", 10));
        farmService.addChild(tree301.getId(), new HarvestRecord("October Pick", 53.0, LocalDate.of(2026, 10, 4)));
        farmService.addChild(tree301.getId(), new TreatmentRecord("Dormant Oil", "Horticultural Oil", 1.8, LocalDate.of(2026, 3, 8)));
        farmService.addChild(tree301.getId(), new MaintenanceRecord("Base Mulching", "Mulching", "Mihai Radu", LocalDate.of(2026, 4, 21)));
        farmService.addChild(tree301.getId(), new QualityGradeRecord("Cider Grade Lot", QualityGrade.C, 68, LocalDate.of(2026, 10, 5)));
        farmService.addChild(tree301.getId(), new ObservationNote("Wind Damage", "Minor hail scarring on outer branches.", LocalDate.of(2026, 8, 15)));

        return farm;
    }

    private AppleFarm seedRedAppleHighland() {
        AppleFarm farm = farmService.createFarm(new AppleFarm("RedApple Highland", "Timis"));

        BaseFarmElement eastTerrace = farmService.addChild(farm.getId(), new Orchard("East Terrace", 6.0));
        BaseFarmElement block1 = farmService.addChild(eastTerrace.getId(), new Section("Block 1", "Alluvial"));

        BaseFarmElement tree401 = farmService.addChild(block1.getId(), new AppleTree("Tree #401", "Fuji", 6));
        farmService.addChild(tree401.getId(), new HarvestRecord("Late Autumn Pick", 49.4, LocalDate.of(2026, 10, 14)));
        farmService.addChild(tree401.getId(), new TreatmentRecord("Calcium Foliar", "Calcium Chloride", 0.9, LocalDate.of(2026, 7, 18)));
        farmService.addChild(tree401.getId(), new MaintenanceRecord("Canopy Thinning", "Thinning", "Elena Muresan", LocalDate.of(2026, 6, 3)));
        farmService.addChild(tree401.getId(), new QualityGradeRecord("Export Grade", QualityGrade.A, 93, LocalDate.of(2026, 10, 15)));
        farmService.addChild(tree401.getId(), new ObservationNote("Storage Ready", "Firm flesh ideal for cold storage.", LocalDate.of(2026, 10, 16)));

        BaseFarmElement tree402 = farmService.addChild(block1.getId(), new AppleTree("Tree #402", "Gala", 3));
        farmService.addChild(tree402.getId(), new HarvestRecord("Young Tree Pick", 19.5, LocalDate.of(2026, 8, 29)));
        farmService.addChild(tree402.getId(), new MaintenanceRecord("Stake Adjustment", "Trellis Support", "Elena Muresan", LocalDate.of(2026, 5, 11)));
        farmService.addChild(tree402.getId(), new QualityGradeRecord("Local Market Lot", QualityGrade.B, 86, LocalDate.of(2026, 8, 30)));

        return farm;
    }
}
