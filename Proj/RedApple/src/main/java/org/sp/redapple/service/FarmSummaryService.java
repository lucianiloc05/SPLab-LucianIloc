package org.sp.redapple.service;

import org.sp.redapple.strategy.FormattedSummary;
import org.sp.redapple.visitor.FarmSummary;

/**
 * Service contract for computing and formatting {@code <summary>} reports
 * across any node or subtree in the farm hierarchy.
 */
public interface FarmSummaryService {

    FarmSummary summarizeElement(Long id);

    FormattedSummary formatSummary(Long id, String format);
}
