package org.sp.redapple.visitor;

import org.sp.redapple.model.ElementType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Cycle-free tree projection produced by {@link FarmViewVisitor} for the
 * {@code <view>} operation and JSON API responses.
 */
public record FarmTreeNode(
    Long id,
    ElementType type,
    String name,
    Map<String, Object> attributes,
    List<FarmTreeNode> children
) {
    public static FarmTreeNode container(Long id, ElementType type, String name, Map<String, Object> attributes) {
        return new FarmTreeNode(id, type, name, Collections.unmodifiableMap(attributes), new ArrayList<>());
    }

    public static FarmTreeNode leaf(Long id, ElementType type, String name, Map<String, Object> attributes) {
        return new FarmTreeNode(id, type, name, Collections.unmodifiableMap(attributes), List.of());
    }
}
