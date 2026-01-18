package com.healthflow.request.api.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record CitizenDto(
    @NotBlank String fullName,
    LocalDate birthDate,
    String phone,
    String email,
    String address
) {}
