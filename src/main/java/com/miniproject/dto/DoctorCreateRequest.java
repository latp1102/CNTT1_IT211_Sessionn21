package com.miniproject.dto;

import jakarta.validation.constraints.NotBlank;

public record DoctorCreateRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String fullName,
        String specialization,
        String phone,
        String email
) {
}
