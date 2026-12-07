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
public class ObservationNote extends TreeRecord {

    private String content;

    public ObservationNote(String name, String content, LocalDate recordedDate) {
        super(name, recordedDate);
        this.content = content;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.OBSERVATION;
    }

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }
}
