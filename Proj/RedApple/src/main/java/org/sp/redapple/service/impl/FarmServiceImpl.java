package org.sp.redapple.service.impl;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.AppleTree;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.model.FarmContainer;
import org.sp.redapple.model.HarvestRecord;
import org.sp.redapple.model.MaintenanceRecord;
import org.sp.redapple.model.ObservationNote;
import org.sp.redapple.model.Orchard;
import org.sp.redapple.model.QualityGradeRecord;
import org.sp.redapple.model.Section;
import org.sp.redapple.model.TreatmentRecord;
import org.sp.redapple.repository.AppleFarmRepository;
import org.sp.redapple.repository.FarmElementRepository;
import org.sp.redapple.service.FarmService;
import org.sp.redapple.visitor.FarmTreeNode;
import org.sp.redapple.visitor.FarmViewVisitor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FarmServiceImpl implements FarmService {

    private final AppleFarmRepository appleFarmRepository;
    private final FarmElementRepository farmElementRepository;

    @Override
    @Transactional
    public AppleFarm createFarm(AppleFarm farm) {
        Objects.requireNonNull(farm, "Farm must not be null.");
        validateElementName(farm);
        return appleFarmRepository.saveAndFlush(farm);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FarmTreeNode> listFarms() {
        return appleFarmRepository.findAll().stream()
            .map(farm -> {
                FarmViewVisitor visitor = new FarmViewVisitor();
                farm.accept(visitor);
                return visitor.getRootNode();
            })
            .toList();
    }

    @Override
    @Transactional
    public BaseFarmElement addChild(Long parentId, BaseFarmElement child) {
        Objects.requireNonNull(child, "Child element must not be null.");
        validateElementName(child);

        BaseFarmElement parent = findElementOrThrow(parentId);
        if (!(parent instanceof FarmContainer container)) {
            throw new IllegalArgumentException(
                "Element #" + parentId + " (" + parent.getElementType() + ") is a leaf and cannot contain children."
            );
        }

        container.add(child);
        return farmElementRepository.saveAndFlush(child);
    }

    @Override
    @Transactional
    public FarmTreeNode updateElement(Long id, BaseFarmElement updates) {
        Objects.requireNonNull(updates, "Updated element payload must not be null.");
        validateElementName(updates);

        BaseFarmElement existing = findElementOrThrow(id);
        if (existing.getElementType() != updates.getElementType()) {
            throw new IllegalArgumentException(
                "Cannot change element type from " + existing.getElementType() + " to " + updates.getElementType() + "."
            );
        }

        existing.setName(updates.getName());
        applySubclassFields(existing, updates);
        BaseFarmElement saved = farmElementRepository.saveAndFlush(existing);

        FarmViewVisitor visitor = new FarmViewVisitor();
        saved.accept(visitor);
        return visitor.getRootNode();
    }

    private static void applySubclassFields(BaseFarmElement existing, BaseFarmElement updates) {
        switch (existing) {
            case AppleFarm farm -> farm.setLocation(((AppleFarm) updates).getLocation());
            case Orchard orchard -> orchard.setAreaHectares(((Orchard) updates).getAreaHectares());
            case Section section -> section.setSoilType(((Section) updates).getSoilType());
            case AppleTree tree -> {
                AppleTree incoming = (AppleTree) updates;
                tree.setVariety(incoming.getVariety());
                tree.setAgeYears(incoming.getAgeYears());
            }
            case HarvestRecord harvest -> {
                HarvestRecord incoming = (HarvestRecord) updates;
                harvest.setWeightKg(incoming.getWeightKg());
                if (incoming.getRecordedDate() != null) {
                    harvest.setRecordedDate(incoming.getRecordedDate());
                }
            }
            case TreatmentRecord treatment -> {
                TreatmentRecord incoming = (TreatmentRecord) updates;
                treatment.setSubstance(incoming.getSubstance());
                treatment.setDosageLiters(incoming.getDosageLiters());
                if (incoming.getRecordedDate() != null) {
                    treatment.setRecordedDate(incoming.getRecordedDate());
                }
            }
            case MaintenanceRecord maintenance -> {
                MaintenanceRecord incoming = (MaintenanceRecord) updates;
                maintenance.setActionType(incoming.getActionType());
                maintenance.setPerformedBy(incoming.getPerformedBy());
                if (incoming.getRecordedDate() != null) {
                    maintenance.setRecordedDate(incoming.getRecordedDate());
                }
            }
            case QualityGradeRecord quality -> {
                QualityGradeRecord incoming = (QualityGradeRecord) updates;
                if (incoming.getGrade() != null) {
                    quality.setGrade(incoming.getGrade());
                }
                quality.setScore(incoming.getScore());
                if (incoming.getRecordedDate() != null) {
                    quality.setRecordedDate(incoming.getRecordedDate());
                }
            }
            case ObservationNote note -> {
                ObservationNote incoming = (ObservationNote) updates;
                note.setContent(incoming.getContent());
                if (incoming.getRecordedDate() != null) {
                    note.setRecordedDate(incoming.getRecordedDate());
                }
            }
            default -> throw new IllegalArgumentException("Unsupported element type: " + existing.getElementType());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FarmTreeNode viewElement(Long id) {
        BaseFarmElement element = findElementOrThrow(id);
        FarmViewVisitor visitor = new FarmViewVisitor();
        element.accept(visitor);
        return visitor.getRootNode();
    }

    @Override
    @Transactional
    public BaseFarmElement deleteElement(Long id) {
        BaseFarmElement element = findElementOrThrow(id);
        BaseFarmElement parentRef = element.getParent();

        if (parentRef != null && parentRef.getId() != null) {
            BaseFarmElement loadedParent = farmElementRepository.findById(parentRef.getId()).orElse(null);
            if (loadedParent instanceof FarmContainer container) {
                container.remove(element);
                farmElementRepository.saveAndFlush(container);
                return element;
            }
        }

        farmElementRepository.delete(element);
        farmElementRepository.flush();
        return element;
    }

    private BaseFarmElement findElementOrThrow(Long id) {
        return farmElementRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Farm element not found: " + id));
    }

    private static void validateElementName(BaseFarmElement element) {
        if (element.getName() == null || element.getName().isBlank()) {
            throw new IllegalArgumentException("Element name must not be blank.");
        }
        element.setName(element.getName().trim());
    }
}
