package com.healthflow.request.api.dto.dashboard;

import com.healthflow.request.domain.PriorityLevel;

public record CountByPriorityDto(
    PriorityLevel priority,
    long count
) {}
