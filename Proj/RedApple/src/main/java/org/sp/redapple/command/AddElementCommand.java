package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.observer.FarmEvent;
import org.sp.redapple.observer.FarmEventAction;

@RequiredArgsConstructor
public class AddElementCommand implements Command<BaseFarmElement> {

    private final CommandContext context;
    private final Long parentId;
    private final BaseFarmElement child;

    @Override
    public BaseFarmElement execute() {
        BaseFarmElement saved = context.getFarmService().addChild(parentId, child);
        context.getFarmSubject().notifyObservers(FarmEvent.of(FarmEventAction.ELEMENT_ADDED, saved, parentId));
        return saved;
    }
}
