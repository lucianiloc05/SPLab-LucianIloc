package org.sp.redapple.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sp.redapple.visitor.FarmVisitor;

import java.time.LocalDate;

@Entity
@Table(name = "treatment_records")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class TreatmentRecord extends TreeRecord {

    private String substance;

    @Column(name = "dosage_liters", nullable = false)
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

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }
}
