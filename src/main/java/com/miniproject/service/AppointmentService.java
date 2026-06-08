package com.miniproject.service;

import com.miniproject.dto.AppointmentCreateRequest;
import com.miniproject.entity.Appointment;
import com.miniproject.entity.Doctor;
import com.miniproject.entity.Patient;
import com.miniproject.enums.AppointmentStatus;
import com.miniproject.repository.AppointmentRepository;
import com.miniproject.repository.DoctorRepository;
import com.miniproject.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public Appointment bookAppointment(String patientUsername, AppointmentCreateRequest request) {
        Patient patient = patientRepository.findByUserUsername(patientUsername)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bệnh nhân"));

        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bác sĩ"));

        if (!doctor.isActive()) {
            throw new IllegalArgumentException("Bác sĩ hiện không hoạt động");
        }

        boolean duplicated = appointmentRepository.existsByDoctorIdAndAppointmentTime(
                doctor.getId(),
                request.appointmentTime()
        );

        if (duplicated) {
            throw new IllegalArgumentException("Bác sĩ đã có lịch ở khung giờ này");
        }

        Appointment appointment = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(request.appointmentTime())
                .reason(request.reason())
                .status(AppointmentStatus.BOOKED)
                .build();

        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getMyAppointments(String patientUsername) {
        Patient patient = patientRepository.findByUserUsername(patientUsername)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bệnh nhân"));

        return appointmentRepository.findByPatientId(patient.getId())
                .stream()
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .toList();
    }

    public List<Appointment> getDoctorAppointmentsToday(String doctorUsername) {
        Doctor doctor = doctorRepository.findByUserUsername(doctorUsername)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bác sĩ"));

        LocalDate today = LocalDate.now();

        return appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(
                        doctor.getId(),
                        today.atStartOfDay(),
                        today.plusDays(1).atStartOfDay()
                )
                .stream()
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .toList();
    }
}
