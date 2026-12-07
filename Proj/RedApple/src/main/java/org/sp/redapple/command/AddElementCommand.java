package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.BaseFarmElement;

@RequiredArgsConstructor
public class AddElementCommand implements Command<BaseFarmElement> {

    private final CommandContext context;
    private final Long parentId;
    private final BaseFarmElement child;

    @Override
    public BaseFarmElement execute() {
        return context.getFarmService().addChild(parentId, child);
    }
}
