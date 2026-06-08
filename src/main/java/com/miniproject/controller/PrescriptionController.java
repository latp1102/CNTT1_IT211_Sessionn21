package com.miniproject.controller;

import com.miniproject.dto.PrescriptionCreateRequest;
import com.miniproject.entity.Prescription;
import com.miniproject.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Prescription> create(
            Principal principal,
            @Valid @RequestBody PrescriptionCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prescriptionService.createPrescription(principal.getName(), request));
    }

    @GetMapping("/my-history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<Prescription>> myHistory(Principal principal) {
        return ResponseEntity.ok(prescriptionService.getMyHistory(principal.getName()));
    }
}
