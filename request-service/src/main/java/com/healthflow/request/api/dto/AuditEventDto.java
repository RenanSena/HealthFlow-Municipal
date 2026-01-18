package com.healthflow.request.api.dto;

import com.healthflow.request.domain.ActorType;
import com.healthflow.request.domain.AuditEventType;
import java.time.Instant;
import java.util.UUID;

public record AuditEventDto(
    UUID id,
    AuditEventType eventType,
    ActorType actorType,
    String actorUsername,
    String actorId,
    String payloadJson,
    Instant createdAt
) {}
