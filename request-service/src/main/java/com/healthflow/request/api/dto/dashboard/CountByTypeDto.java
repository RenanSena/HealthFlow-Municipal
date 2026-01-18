package com.healthflow.request.api.dto.dashboard;

import com.healthflow.request.domain.RequestType;

public record CountByTypeDto(
    RequestType requestType,
    long count
) {}
