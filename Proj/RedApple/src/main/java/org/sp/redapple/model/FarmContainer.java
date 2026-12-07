package org.sp.redapple.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Abstract Composite node that manages child {@link FarmElement} instances
 * while enforcing strict domain hierarchy rules and single-parent ownership.
 */
@Entity
@Table(name = "farm_containers")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class FarmContainer extends BaseFarmElement {

    @OneToMany(
        targetEntity = BaseFarmElement.class,
        mappedBy = "parent",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<FarmElement> children = new ArrayList<>();

    protected FarmContainer(String name) {
        super(name);
    }

    protected abstract boolean acceptsChild(FarmElement candidate);

    @Override
    @JsonIgnore
    public boolean isComposite() {
        return true;
    }

    @Override
    public List<FarmElement> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void add(FarmElement element) {
        Objects.requireNonNull(element, "Child element must not be null.");
        if (element == this) {
            throw new IllegalArgumentException("An element cannot be added as a child of itself.");
        }
        if (!acceptsChild(element)) {
            throw new IllegalArgumentException(
                element.getClass().getSimpleName() + " cannot be added to " + getClass().getSimpleName() + "."
            );
        }
        if (!(element instanceof BaseFarmElement child)) {
            throw new IllegalArgumentException("Unsupported FarmElement implementation: " + element.getClass().getName());
        }
        if (child.getParent() != null) {
            throw new IllegalStateException(
                child.getName() + " is already attached to " + child.getParent().getName() + "."
            );
        }
        child.setParent(this);
        children.add(child);
    }

    @Override
    public void remove(FarmElement element) {
        if (element instanceof BaseFarmElement child && children.remove(child)) {
            child.setParent(null);
        }
    }

    @Override
    public FarmElement get(int index) {
        return children.get(index);
    }
}
