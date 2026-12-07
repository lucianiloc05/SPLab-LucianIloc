package org.sp.redapple.command;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.observer.FarmEvent;
import org.sp.redapple.observer.FarmEventAction;

@RequiredArgsConstructor
public class CreateFarmCommand implements Command<AppleFarm> {

    private final CommandContext context;
    private final AppleFarm farm;

    @Override
    public AppleFarm execute() {
        AppleFarm saved = context.getFarmService().createFarm(farm);
        context.getFarmSubject().notifyObservers(FarmEvent.of(FarmEventAction.FARM_CREATED, saved, null));
        return saved;
    }
}
