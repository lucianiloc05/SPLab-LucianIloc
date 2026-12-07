package org.sp.redapple.model;

import org.sp.redapple.visitor.FarmVisitor;

import java.util.Collections;
import java.util.List;

/**
 * Component contract in the Composite pattern representing any node
 * in the RedApple farm hierarchy (both containers and leaf records).
 */
public interface FarmElement {

    Long getId();

    String getName();

    ElementType getElementType();

    void accept(FarmVisitor visitor);

    default boolean isComposite() {
        return false;
    }

    void add(FarmElement element);

    void remove(FarmElement element);

    FarmElement get(int index);

    default List<FarmElement> getChildren() {
        return Collections.emptyList();
    }
}
