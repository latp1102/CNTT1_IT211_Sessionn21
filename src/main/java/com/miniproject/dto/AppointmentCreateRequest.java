package com.miniproject.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AppointmentCreateRequest(
        @NotNull Long doctorId,
        @Future LocalDateTime appointmentTime,
        String reason
) {
}
