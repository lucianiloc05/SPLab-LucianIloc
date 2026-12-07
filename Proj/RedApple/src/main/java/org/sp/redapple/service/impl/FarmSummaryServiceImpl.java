package org.sp.redapple.service.impl;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.repository.FarmElementRepository;
import org.sp.redapple.service.FarmSummaryService;
import org.sp.redapple.strategy.FormattedSummary;
import org.sp.redapple.strategy.SummaryFormatRegistry;
import org.sp.redapple.visitor.FarmSummary;
import org.sp.redapple.visitor.FarmSummaryVisitor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class FarmSummaryServiceImpl implements FarmSummaryService {

    private final FarmElementRepository farmElementRepository;
    private final SummaryFormatRegistry summaryFormatRegistry;

    @Override
    @Transactional(readOnly = true)
    public FarmSummary summarizeElement(Long id) {
        BaseFarmElement element = farmElementRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Farm element not found: " + id));
        FarmSummaryVisitor visitor = new FarmSummaryVisitor();
        element.accept(visitor);
        return visitor.buildSummary();
    }

    @Override
    @Transactional(readOnly = true)
    public FormattedSummary formatSummary(Long id, String format) {
        FarmSummary summary = summarizeElement(id);
        return summaryFormatRegistry.format(summary, format);
    }
}
