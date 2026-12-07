package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.observer.FarmEvent;
import org.sp.redapple.observer.FarmEventAction;

@RequiredArgsConstructor
public class DeleteElementCommand implements Command<BaseFarmElement> {

    private final CommandContext context;
    private final Long elementId;

    @Override
    public BaseFarmElement execute() {
        BaseFarmElement deleted = context.getFarmService().deleteElement(elementId);
        context.getFarmSubject().notifyObservers(FarmEvent.of(FarmEventAction.ELEMENT_DELETED, deleted, null));
        return deleted;
    }
}
