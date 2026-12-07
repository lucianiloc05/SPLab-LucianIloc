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
@Table(name = "apple_trees")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class AppleTree extends FarmContainer {

    private String variety;

    @Column(name = "age_years", nullable = false)
    private int ageYears;

    public AppleTree(String name, String variety, int ageYears) {
        super(name);
        this.variety = variety;
        setAgeYears(ageYears);
    }

    public void setAgeYears(int ageYears) {
        if (ageYears < 0) {
            throw new IllegalArgumentException("Tree age in years must not be negative.");
        }
        this.ageYears = ageYears;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.TREE;
    }

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    protected boolean acceptsChild(FarmElement candidate) {
        return candidate instanceof TreeRecord;
    }
}
