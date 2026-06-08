package com.miniproject.service;

import com.miniproject.dto.PrescriptionCreateRequest;
import com.miniproject.dto.PrescriptionItemRequest;
import com.miniproject.entity.*;
import com.miniproject.enums.AppointmentStatus;
import com.miniproject.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;

    @Transactional
    public Prescription createPrescription(String doctorUsername, PrescriptionCreateRequest request) {
        Doctor doctor = doctorRepository.findByUserUsername(doctorUsername)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bác sĩ"));

        Appointment appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy lịch khám"));

        if (!Objects.equals(appointment.getDoctor().getId(), doctor.getId())) {
            throw new IllegalArgumentException("Bác sĩ không được kê đơn cho lịch khám của bác sĩ khác");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("Không thể kê đơn cho lịch khám đã hủy");
        }

        Prescription prescription = Prescription.builder()
                .appointment(appointment)
                .doctor(doctor)
                .patient(appointment.getPatient())
                .diagnosis(request.diagnosis())
                .createdAt(LocalDateTime.now())
                .build();

        List<PrescriptionItem> items = request.items()
                .stream()
                .map(itemRequest -> buildItem(itemRequest, prescription))
                .toList();

        prescription.getItems().addAll(items);
        appointment.setStatus(AppointmentStatus.DONE);

        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> getMyHistory(String patientUsername) {
        Patient patient = patientRepository.findByUserUsername(patientUsername)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bệnh nhân"));

        return prescriptionRepository.findByPatientId(patient.getId());
    }

    private PrescriptionItem buildItem(
            PrescriptionItemRequest request,
            Prescription prescription
    ) {
        Medicine medicine = medicineRepository.findById(request.medicineId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy thuốc"));

        if (!medicine.isActive()) {
            throw new IllegalArgumentException("Thuốc đã ngừng hoạt động");
        }

        return PrescriptionItem.builder()
                .medicine(medicine)
                .quantity(request.quantity())
                .dosage(request.dosage())
                .instructions(request.instructions())
                .prescription(prescription)
                .build();
    }
}
