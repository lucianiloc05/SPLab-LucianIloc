package org.sp.redapple.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "farm_elements")
@Inheritance(strategy = InheritanceType.JOINED)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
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
