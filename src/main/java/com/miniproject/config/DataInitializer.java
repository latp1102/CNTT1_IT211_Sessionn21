package com.miniproject.config;

import com.miniproject.entity.*;
import com.miniproject.enums.Role;
import com.miniproject.repository.DoctorRepository;
import com.miniproject.repository.MedicineRepository;
import com.miniproject.repository.PatientRepository;
import com.miniproject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername("admin")) {
            return;
        }

        AppUser admin = AppUser.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .fullName("Eco Health Admin")
                .role(Role.ADMIN)
                .active(true)
                .build();

        userRepository.save(admin);

        AppUser doctorUser = AppUser.builder()
                .username("doctor1")
                .password(passwordEncoder.encode("doctor123"))
                .fullName("Dr. Nguyen Van A")
                .role(Role.DOCTOR)
                .active(true)
                .build();

        Doctor doctor = Doctor.builder()
                .fullName("Dr. Nguyen Van A")
                .specialization("Nội tổng quát")
                .phone("0901000001")
                .email("doctor1@ecohealth.vn")
                .active(true)
                .user(userRepository.save(doctorUser))
                .build();

        doctorRepository.save(doctor);

        AppUser patientUser = AppUser.builder()
                .username("patient1")
                .password(passwordEncoder.encode("patient123"))
                .fullName("Tran Thi B")
                .role(Role.PATIENT)
                .active(true)
                .build();

        Patient patient = Patient.builder()
                .fullName("Tran Thi B")
                .dateOfBirth(LocalDate.of(2000, 5, 10))
                .gender("FEMALE")
                .phone("0902000002")
                .address("Ha Noi")
                .active(true)
                .user(userRepository.save(patientUser))
                .build();

        patientRepository.save(patient);

        medicineRepository.save(Medicine.builder()
                .name("Paracetamol")
                .unit("viên")
                .description("Giảm đau, hạ sốt")
                .price(new BigDecimal("2500"))
                .active(true)
                .build());

        medicineRepository.save(Medicine.builder()
                .name("Vitamin C")
                .unit("viên")
                .description("Bổ sung vitamin")
                .price(new BigDecimal("1500"))
                .active(true)
                .build());
    }
}
