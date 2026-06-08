package com.miniproject.service;

import com.miniproject.dto.AppointmentCreateRequest;
import com.miniproject.entity.*;
import com.miniproject.repository.AppointmentRepository;
import com.miniproject.repository.DoctorRepository;
import com.miniproject.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    @Test
    void bookAppointment_whenDoctorBusy_shouldThrowException() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);

        Patient patient = Patient.builder()
                .id(1L)
                .fullName("Patient")
                .active(true)
                .build();

        Doctor doctor = Doctor.builder()
                .id(1L)
                .fullName("Doctor")
                .active(true)
                .build();

        AppointmentCreateRequest request = new AppointmentCreateRequest(
                1L,
                time,
                "Khám tổng quát"
        );

        when(patientRepository.findByUserUsername("patient1")).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTime(1L, time)).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment("patient1", request)
        );
    }

    @Test
    void bookAppointment_success() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);

        Patient patient = Patient.builder()
                .id(1L)
                .fullName("Patient")
                .active(true)
                .build();

        Doctor doctor = Doctor.builder()
                .id(1L)
                .fullName("Doctor")
                .active(true)
                .build();

        Appointment appointment = Appointment.builder()
                .id(1L)
                .patient(patient)
                .doctor(doctor)
                .appointmentTime(time)
                .reason("Khám tổng quát")
                .build();

        AppointmentCreateRequest request = new AppointmentCreateRequest(
                1L,
                time,
                "Khám tổng quát"
        );

        when(patientRepository.findByUserUsername("patient1")).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTime(1L, time)).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        Appointment result = appointmentService.bookAppointment("patient1", request);

        assertEquals(1L, result.getId());
        verify(appointmentRepository).save(any(Appointment.class));
    }
}
