package com.healthflow.request.api;

import java.time.Instant;
import java.util.UUID;

public record HealthRequestResponse(
    UUID id,
    UUID citizenId,
    String requestType,
    String status,
    Instant createdAt
) {}
