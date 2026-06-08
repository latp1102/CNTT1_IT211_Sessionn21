package com.miniproject.service;

import com.miniproject.dto.DoctorCreateRequest;
import com.miniproject.dto.DoctorUpdateRequest;
import com.miniproject.entity.AppUser;
import com.miniproject.entity.Doctor;
import com.miniproject.enums.Role;
import com.miniproject.repository.DoctorRepository;
import com.miniproject.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Doctor create(DoctorCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        AppUser user = AppUser.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.DOCTOR)
                .active(true)
                .build();

        userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .fullName(request.fullName())
                .specialization(request.specialization())
                .phone(request.phone())
                .email(request.email())
                .active(true)
                .user(user)
                .build();

        return doctorRepository.save(doctor);
    }

    public List<Doctor> findAll() {
        return doctorRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Doctor::getId))
                .toList();
    }

    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bác sĩ"));
    }

    public Doctor update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = findById(id);

        doctor.setFullName(request.fullName());
        doctor.setSpecialization(request.specialization());
        doctor.setPhone(request.phone());
        doctor.setEmail(request.email());

        doctor.getUser().setFullName(request.fullName());

        return doctorRepository.save(doctor);
    }

    public void delete(Long id) {
        Doctor doctor = findById(id);

        doctor.setActive(false);
        doctor.getUser().setActive(false);

        doctorRepository.save(doctor);
    }
}
