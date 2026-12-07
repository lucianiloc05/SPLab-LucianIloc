package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.visitor.FarmTreeNode;

@RequiredArgsConstructor
public class ViewElementCommand implements Command<FarmTreeNode> {

    private final CommandContext context;
    private final Long elementId;

    @Override
    public FarmTreeNode execute() {
        return context.getFarmService().viewElement(elementId);
    }
}
