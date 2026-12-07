package org.sp.redapple.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = AppleFarm.class, name = "FARM"),
    @JsonSubTypes.Type(value = Orchard.class, name = "ORCHARD"),
    @JsonSubTypes.Type(value = Section.class, name = "SECTION"),
    @JsonSubTypes.Type(value = AppleTree.class, name = "TREE"),
    @JsonSubTypes.Type(value = HarvestRecord.class, name = "HARVEST"),
    @JsonSubTypes.Type(value = TreatmentRecord.class, name = "TREATMENT"),
    @JsonSubTypes.Type(value = MaintenanceRecord.class, name = "MAINTENANCE"),
    @JsonSubTypes.Type(value = QualityGradeRecord.class, name = "QUALITY_GRADE"),
    @JsonSubTypes.Type(value = ObservationNote.class, name = "OBSERVATION")
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public abstract class BaseFarmElement implements FarmElement {

    private Long id;

    private String name;

    @JsonIgnore
    private BaseFarmElement parent;

    protected BaseFarmElement(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Element name must not be blank.");
        }
        this.name = name.trim();
    }

    @Override
    @JsonIgnore
    public abstract ElementType getElementType();

    @Override
    @JsonIgnore
    public boolean isComposite() {
        return false;
    }

    @Override
    public void add(FarmElement element) {
        throw new UnsupportedOperationException(
            getClass().getSimpleName() + " is a leaf node and cannot contain children."
        );
    }

    @Override
    public void remove(FarmElement element) {
        throw new UnsupportedOperationException(
            getClass().getSimpleName() + " is a leaf node and has no children to remove."
        );
    }

    @Override
    public FarmElement get(int index) {
        throw new UnsupportedOperationException(
            getClass().getSimpleName() + " is a leaf node and has no children."
        );
    }
}
