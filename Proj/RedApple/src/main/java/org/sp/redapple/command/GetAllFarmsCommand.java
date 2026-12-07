package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.visitor.FarmTreeNode;

import java.util.List;

@RequiredArgsConstructor
public class GetAllFarmsCommand implements Command<List<FarmTreeNode>> {

    private final CommandContext context;

    @Override
    public List<FarmTreeNode> execute() {
        return context.getFarmService().listFarms();
    }
}
