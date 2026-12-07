package org.sp.redapple.command;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.sp.redapple.service.FarmService;
import org.sp.redapple.service.FarmSummaryService;
import org.springframework.stereotype.Component;

/**
 * Shared execution context injecting application services into command instances.
 */
@Component
@RequiredArgsConstructor
@Getter
public class CommandContext {

    private final FarmService farmService;
    private final FarmSummaryService farmSummaryService;
}
