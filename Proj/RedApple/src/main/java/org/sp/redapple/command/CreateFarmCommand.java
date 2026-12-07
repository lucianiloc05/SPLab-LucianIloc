package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.AppleFarm;

@RequiredArgsConstructor
public class CreateFarmCommand implements Command<AppleFarm> {

    private final CommandContext context;
    private final AppleFarm farm;

    @Override
    public AppleFarm execute() {
        return context.getFarmService().createFarm(farm);
    }
}
