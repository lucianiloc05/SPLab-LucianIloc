package org.sp.redapple.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class AppleFarm extends FarmContainer {

    private String location;

    public AppleFarm(String name, String location) {
        super(name);
        this.location = location;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.FARM;
    }

    @Override
    protected boolean acceptsChild(FarmElement candidate) {
        return candidate instanceof Orchard;
    }
}
