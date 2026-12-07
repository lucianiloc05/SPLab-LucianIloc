package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.strategy.FormattedSummary;

@RequiredArgsConstructor
public class GetSummaryCommand implements Command<FormattedSummary> {

    private final CommandContext context;
    private final Long elementId;
    private final String format;

    @Override
    public FormattedSummary execute() {
        return context.getFarmSummaryService().formatSummary(elementId, format);
    }
}
