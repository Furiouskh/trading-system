package com.tradesystem.api;

import com.tradesystem.service.LiveUpdateService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/live")
public class LiveUpdateController {

    private final LiveUpdateService liveUpdateService;

    public LiveUpdateController(LiveUpdateService liveUpdateService) {
        this.liveUpdateService = liveUpdateService;
    }

    @GetMapping
    public SseEmitter stream() {
        return liveUpdateService.subscribe();
    }
}
