package com.miniproject.controller;

import com.miniproject.dto.AppointmentCreateRequest;
import com.miniproject.entity.Appointment;
import com.miniproject.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<Appointment> bookAppointment(
            Principal principal,
            @Valid @RequestBody AppointmentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.bookAppointment(principal.getName(), request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<Appointment>> myAppointments(Principal principal) {
        return ResponseEntity.ok(appointmentService.getMyAppointments(principal.getName()));
    }

    @GetMapping("/doctor/today")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<Appointment>> doctorAppointmentsToday(Principal principal) {
        return ResponseEntity.ok(appointmentService.getDoctorAppointmentsToday(principal.getName()));
    }
}
