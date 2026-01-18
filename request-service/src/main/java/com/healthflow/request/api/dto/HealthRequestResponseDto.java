package com.healthflow.request.api.dto;

import com.healthflow.request.domain.PriorityLevel;
import com.healthflow.request.domain.RequestChannel;
import com.healthflow.request.domain.RequestStatus;
import com.healthflow.request.domain.RequestType;
import java.time.Instant;
import java.util.UUID;

public record HealthRequestResponseDto(
    UUID id,
    UUID citizenId,
    RequestType requestType,
    PriorityLevel priority,
    RequestStatus status,
    RequestChannel channel,
    Instant createdAt,
    Instant dueAt,
    boolean slaBreached
) {}
