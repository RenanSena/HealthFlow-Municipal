package com.healthflow.request.api.dto.dashboard;

import com.healthflow.request.domain.RequestStatus;

public record CountByStatusDto(
    RequestStatus status,
    long count
) {}
