package org.sp.redapple.service.impl;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.model.FarmContainer;
import org.sp.redapple.repository.AppleFarmRepository;
import org.sp.redapple.repository.FarmElementRepository;
import org.sp.redapple.service.FarmService;
import org.sp.redapple.visitor.FarmSummary;
import org.sp.redapple.visitor.FarmSummaryVisitor;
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
    @Transactional(readOnly = true)
    public FarmTreeNode viewElement(Long id) {
        BaseFarmElement element = findElementOrThrow(id);
        FarmViewVisitor visitor = new FarmViewVisitor();
        element.accept(visitor);
        return visitor.getRootNode();
    }

    @Override
    @Transactional(readOnly = true)
    public FarmSummary summarizeElement(Long id) {
        BaseFarmElement element = findElementOrThrow(id);
        FarmSummaryVisitor visitor = new FarmSummaryVisitor();
        element.accept(visitor);
        return visitor.buildSummary();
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
