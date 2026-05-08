package com.tradesystem.messaging;

import com.tradesystem.model.LiveUpdateMessage;
import com.tradesystem.service.LiveUpdateService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LiveUpdateConsumer {

    private final LiveUpdateService liveUpdateService;

    public LiveUpdateConsumer(LiveUpdateService liveUpdateService) {
        this.liveUpdateService = liveUpdateService;
    }

    @KafkaListener(topics = "${app.topics.live-updates}", groupId = "live-update-consumer")
    public void consume(LiveUpdateMessage message) {
        liveUpdateService.push(message);
    }
}

