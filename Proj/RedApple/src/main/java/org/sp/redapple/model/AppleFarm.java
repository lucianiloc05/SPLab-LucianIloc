package org.sp.redapple.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sp.redapple.visitor.FarmVisitor;

@Entity
@Table(name = "apple_farms")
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
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    protected boolean acceptsChild(FarmElement candidate) {
        return candidate instanceof Orchard;
    }
}
