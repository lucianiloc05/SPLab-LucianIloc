package org.sp.redapple.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sp.redapple.visitor.FarmVisitor;

import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class HarvestRecord extends TreeRecord {

    private double weightKg;

    public HarvestRecord(String name, double weightKg, LocalDate recordedDate) {
        super(name, recordedDate);
        setWeightKg(weightKg);
    }

    public void setWeightKg(double weightKg) {
        if (weightKg < 0) {
            throw new IllegalArgumentException("Harvest weight (kg) must not be negative.");
        }
        this.weightKg = weightKg;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.HARVEST;
    }

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }
}
