package org.sp.redapple.observer;

/**
 * Subject contract managing observer subscriptions and broadcasting {@link FarmEvent} updates.
 */
public interface FarmSubject {

    void attach(FarmObserver observer);

    void detach(FarmObserver observer);

    void notifyObservers(FarmEvent event);
}
