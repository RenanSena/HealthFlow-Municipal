package com.healthflow.request.api.dto;

import com.healthflow.request.domain.RequestChannel;
import com.healthflow.request.domain.RequestType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateHealthRequestDto(
    @NotNull @Valid CitizenDto citizen,
    @NotNull RequestType requestType,
    @NotNull RequestChannel channel,
    String description
) {}
