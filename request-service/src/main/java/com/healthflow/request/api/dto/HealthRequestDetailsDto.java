package com.healthflow.request.api.dto;

import java.util.List;

public record HealthRequestDetailsDto(
    HealthRequestResponseDto request,
    CitizenResponseDto citizen,
    List<AuditEventDto> auditTrail
) {}
