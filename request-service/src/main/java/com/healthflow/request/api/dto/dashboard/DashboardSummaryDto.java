package com.healthflow.request.api.dto.dashboard;

public record DashboardSummaryDto(
    long totalOpen,
    long totalBreached,
    long totalCritical,
    double avgCompletionHours,
    double breachRate
) {}
