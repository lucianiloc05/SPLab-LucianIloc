package org.sp.redapple.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sp.redapple.visitor.FarmVisitor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class Section extends FarmContainer {

    private String soilType;

    public Section(String name, String soilType) {
        super(name);
        this.soilType = soilType;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.SECTION;
    }

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    protected boolean acceptsChild(FarmElement candidate) {
        return candidate instanceof AppleTree;
    }
}
