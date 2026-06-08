package com.miniproject.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PrescriptionItemRequest(
        @NotNull Long medicineId,
        @Min(1) Integer quantity,
        String dosage,
        String instructions
) {
}
