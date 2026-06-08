package com.miniproject.service;

import com.miniproject.dto.PatientCreateRequest;
import com.miniproject.dto.PatientUpdateRequest;
import com.miniproject.entity.AppUser;
import com.miniproject.entity.Patient;
import com.miniproject.enums.Role;
import com.miniproject.repository.PatientRepository;
import com.miniproject.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Patient create(PatientCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        AppUser user = AppUser.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.PATIENT)
                .active(true)
                .build();

        userRepository.save(user);

        Patient patient = Patient.builder()
                .fullName(request.fullName())
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .phone(request.phone())
                .address(request.address())
                .active(true)
                .user(user)
                .build();

        return patientRepository.save(patient);
    }

    public List<Patient> findAll() {
        return patientRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Patient::getId))
                .toList();
    }

    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bệnh nhân"));
    }

    public Patient findMyProfile(String username) {
        return patientRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy hồ sơ bệnh nhân"));
    }

    public Patient update(Long id, PatientUpdateRequest request) {
        Patient patient = findById(id);

        patient.setFullName(request.fullName());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setPhone(request.phone());
        patient.setAddress(request.address());

        patient.getUser().setFullName(request.fullName());

        return patientRepository.save(patient);
    }

    public void delete(Long id) {
        Patient patient = findById(id);

        patient.setActive(false);
        patient.getUser().setActive(false);

        patientRepository.save(patient);
    }
}
