package org.sp.redapple.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sp.redapple.visitor.FarmVisitor;

@Entity
@Table(name = "orchards")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class Orchard extends FarmContainer {

    @Column(name = "area_hectares", nullable = false)
    private double areaHectares;

    public Orchard(String name, double areaHectares) {
        super(name);
        setAreaHectares(areaHectares);
    }

    public void setAreaHectares(double areaHectares) {
        if (areaHectares < 0) {
            throw new IllegalArgumentException("Orchard area must not be negative.");
        }
        this.areaHectares = areaHectares;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.ORCHARD;
    }

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    protected boolean acceptsChild(FarmElement candidate) {
        return candidate instanceof Section;
    }
}
