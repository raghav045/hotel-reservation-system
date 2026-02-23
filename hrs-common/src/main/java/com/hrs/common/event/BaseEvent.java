package com.hrs.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEvent {

    private String eventId;
    private String eventType;
    private String correlationId;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant occurredAt;
    private Integer version;
    private String sourceService;

    protected BaseEvent(String eventType, String sourceService) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.sourceService = sourceService;
        this.occurredAt = Instant.now();
        this.version = 1;
        this.correlationId = "NO-CORRELATION-ID";
    }

}
