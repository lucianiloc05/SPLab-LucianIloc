package org.sp.redapple.controller;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.observer.FarmSubject;
import org.sp.redapple.observer.SseObserver;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * REST controller exposing the Server-Sent Events (SSE) stream for live farm updates.
 */
@RestController
@RequestMapping("/api/farms")
@RequiredArgsConstructor
public class FarmSseController {

    private final FarmSubject farmSubject;

    @GetMapping(path = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        farmSubject.attach(new SseObserver(emitter, farmSubject));
        return emitter;
    }
}
