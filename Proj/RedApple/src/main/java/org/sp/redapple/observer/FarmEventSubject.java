package org.sp.redapple.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe singleton Subject broadcasting RedApple tree mutations
 * to all registered {@link FarmObserver} subscribers.
 */
@Component
public class FarmEventSubject implements FarmSubject {

    private static final Logger log = LoggerFactory.getLogger(FarmEventSubject.class);

    private final List<FarmObserver> observers = new CopyOnWriteArrayList<>();

    @Override
    public void attach(FarmObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(FarmObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(FarmEvent event) {
        for (FarmObserver observer : observers) {
            try {
                observer.update(event);
            } catch (Exception ex) {
                log.debug("Detaching observer after delivery error: {}", ex.getMessage());
                detach(observer);
            }
        }
    }

    public int activeObserverCount() {
        return observers.size();
    }
}
