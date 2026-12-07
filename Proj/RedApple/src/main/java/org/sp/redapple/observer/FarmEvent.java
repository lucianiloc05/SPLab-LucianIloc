package org.sp.redapple.observer;

import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.model.ElementType;

import java.time.Instant;

/**
 * Immutable domain event broadcast to observers whenever the farm tree changes.
 */
public record FarmEvent(
    FarmEventAction action,
    Long elementId,
    Long parentId,
    ElementType elementType,
    String elementName,
    Instant timestamp
) {
    public static FarmEvent of(FarmEventAction action, BaseFarmElement element, Long parentId) {
        return new FarmEvent(
            action,
            element.getId(),
            parentId,
            element.getElementType(),
            element.getName(),
            Instant.now()
        );
    }
}
