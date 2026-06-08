package com.miniproject.dto;

import jakarta.validation.constraints.NotBlank;

public record DoctorUpdateRequest(
        @NotBlank String fullName,
        String specialization,
        String phone,
        String email
) {
}
