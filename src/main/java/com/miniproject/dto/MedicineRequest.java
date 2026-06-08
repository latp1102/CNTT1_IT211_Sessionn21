package com.miniproject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MedicineRequest(
        @NotBlank String name,
        @NotBlank String unit,
        String description,
        @NotNull BigDecimal price
) {
}
