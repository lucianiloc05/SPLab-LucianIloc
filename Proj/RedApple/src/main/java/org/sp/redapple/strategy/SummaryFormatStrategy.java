package org.sp.redapple.strategy;

import org.sp.redapple.visitor.FarmSummary;

/**
 * Strategy contract for formatting a {@link FarmSummary} into different
 * output representations (JSON, Plain Text, CSV, etc.).
 */
public interface SummaryFormatStrategy {

    String formatKey();

    String mediaType();

    String format(FarmSummary summary);
}
