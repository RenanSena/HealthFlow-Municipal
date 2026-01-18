package com.healthflow.request.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record CitizenResponseDto(
    UUID id,
    String fullName,
    String nationalId,
    LocalDate birthDate,
    String phone,
    String email,
    String address
) {}
