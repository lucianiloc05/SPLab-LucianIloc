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
public class MaintenanceRecord extends TreeRecord {

    private String actionType;

    private String performedBy;

    public MaintenanceRecord(String name, String actionType, String performedBy, LocalDate recordedDate) {
        super(name, recordedDate);
        this.actionType = actionType;
        this.performedBy = performedBy;
    }

    public MaintenanceRecord(String name, String actionType, LocalDate recordedDate) {
        this(name, actionType, null, recordedDate);
    }

    @Override
    public ElementType getElementType() {
        return ElementType.MAINTENANCE;
    }

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }
}
