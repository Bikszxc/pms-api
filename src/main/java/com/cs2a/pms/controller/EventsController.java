package com.cs2a.pms.controller;

import com.cs2a.pms.events.QueueEventPublisher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class EventsController {

    private final QueueEventPublisher publisher;

    public EventsController(QueueEventPublisher publisher) {
        this.publisher = publisher;
    }

    @GetMapping("/events")
    public SseEmitter subscribe() {
        return publisher.subscribe();
    }
}
