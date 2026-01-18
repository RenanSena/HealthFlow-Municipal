package com.healthflow.request.api.dto;

import com.healthflow.request.domain.PriorityLevel;
import com.healthflow.request.domain.RequestChannel;
import com.healthflow.request.domain.RequestStatus;
import com.healthflow.request.domain.RequestType;
import java.time.Instant;

public record HealthRequestSearchCriteria(
    RequestStatus status,
    PriorityLevel priority,
    RequestType requestType,
    RequestChannel channel,
    Instant createdFrom,
    Instant createdTo
) {}
