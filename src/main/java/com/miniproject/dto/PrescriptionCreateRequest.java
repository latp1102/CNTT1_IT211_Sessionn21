package com.miniproject.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PrescriptionCreateRequest(
        @NotNull Long appointmentId,
        @NotBlank String diagnosis,
        @Valid
        @Size(min = 1)
        List<PrescriptionItemRequest> items
) {
}
