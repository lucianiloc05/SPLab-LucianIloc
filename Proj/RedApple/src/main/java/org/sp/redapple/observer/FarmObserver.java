package org.sp.redapple.observer;

/**
 * Observer contract in the Observer pattern receiving live {@link FarmEvent} notifications.
 */
@FunctionalInterface
public interface FarmObserver {

    void update(FarmEvent event);
}
