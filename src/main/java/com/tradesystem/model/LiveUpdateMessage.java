package com.tradesystem.model;

import java.time.Instant;

public class LiveUpdateMessage {

    private String stage;
    private String key;
    private String message;
    private Instant timestamp;

    public LiveUpdateMessage() {
    }

    public LiveUpdateMessage(String stage, String key, String message, Instant timestamp) {
        this.stage = stage;
        this.key = key;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}

