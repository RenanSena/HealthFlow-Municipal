package com.healthflow.request.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateHealthRequestRequest(
    @NotNull UUID citizenId,
    @NotBlank String requestType,
    @NotBlank String description,
    @NotBlank String channel
) {}
