package org.sp.redapple.strategy;

/**
 * Result produced by {@link SummaryFormatRegistry} combining the formatted payload
 * with its corresponding HTTP media type.
 */
public record FormattedSummary(String mediaType, String body) {}
