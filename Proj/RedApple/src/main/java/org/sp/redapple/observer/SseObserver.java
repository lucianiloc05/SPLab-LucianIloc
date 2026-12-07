package org.sp.redapple.observer;

import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

/**
 * Concrete Observer streaming {@link FarmEvent} updates as JSON Server-Sent Events
 * over an active HTTP {@link SseEmitter} connection.
 */
public class SseObserver implements FarmObserver {

    private final SseEmitter emitter;
    private final FarmSubject subject;

    public SseObserver(SseEmitter emitter, FarmSubject subject) {
        this.emitter = emitter;
        this.subject = subject;

        emitter.onCompletion(() -> subject.detach(this));
        emitter.onTimeout(() -> {
            subject.detach(this);
            emitter.complete();
        });
        emitter.onError(ex -> subject.detach(this));
    }

    @Override
    public void update(FarmEvent event) {
        try {
            emitter.send(event, MediaType.APPLICATION_JSON);
        } catch (IOException | IllegalStateException ex) {
            subject.detach(this);
            emitter.complete();
        }
    }
}
