package com.miniproject.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record PatientCreateRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String fullName,
        LocalDate dateOfBirth,
        String gender,
        String phone,
        String address
) {
}
