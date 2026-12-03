package com.ledgerguard.live;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@RestController
public class LiveController {

    @GetMapping(path = "/api/live/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents(@RequestParam(defaultValue = "alpha") String tenantId) {
        SseEmitter emitter = new SseEmitter(TimeUnit.MINUTES.toMillis(5));
        var scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                emitter.send(SseEmitter.event()
                        .name("heartbeat")
                        .data(Map.of(
                                "tenantId", tenantId,
                                "timestamp", Instant.now().toString(),
                                "status", "LIVE"
                        )));
            } catch (IOException ex) {
                emitter.completeWithError(ex);
                scheduler.shutdown();
            }
        }, 0, 15, TimeUnit.SECONDS);

        emitter.onCompletion(scheduler::shutdown);
        emitter.onTimeout(scheduler::shutdown);
        emitter.onError(e -> scheduler.shutdown());
        return emitter;
    }
}