package org.sp.redapple.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class TreatmentRecord extends TreeRecord {

    private String substance;

    private double dosageLiters;

    public TreatmentRecord(String name, String substance, double dosageLiters, LocalDate recordedDate) {
        super(name, recordedDate);
        this.substance = substance;
        setDosageLiters(dosageLiters);
    }

    public void setDosageLiters(double dosageLiters) {
        if (dosageLiters < 0) {
            throw new IllegalArgumentException("Treatment dosage (liters) must not be negative.");
        }
        this.dosageLiters = dosageLiters;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.TREATMENT;
    }
}
