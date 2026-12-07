package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.observer.FarmEvent;
import org.sp.redapple.observer.FarmEventAction;
import org.sp.redapple.visitor.FarmTreeNode;

import java.time.Instant;

@RequiredArgsConstructor
public class UpdateElementCommand implements Command<FarmTreeNode> {

    private final CommandContext context;
    private final Long elementId;
    private final BaseFarmElement updates;

    @Override
    public FarmTreeNode execute() {
        FarmTreeNode updated = context.getFarmService().updateElement(elementId, updates);
        context.getFarmSubject().notifyObservers(
            new FarmEvent(
                FarmEventAction.ELEMENT_UPDATED,
                updated.id(),
                null,
                updated.type(),
                updated.name(),
                Instant.now()
            )
        );
        return updated;
    }
}
