package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.BaseFarmElement;

@RequiredArgsConstructor
public class DeleteElementCommand implements Command<BaseFarmElement> {

    private final CommandContext context;
    private final Long elementId;

    @Override
    public BaseFarmElement execute() {
        return context.getFarmService().deleteElement(elementId);
    }
}
