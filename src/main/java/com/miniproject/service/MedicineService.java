package com.miniproject.service;

import com.miniproject.dto.MedicineRequest;
import com.miniproject.entity.Medicine;
import com.miniproject.repository.MedicineRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public Medicine create(MedicineRequest request) {
        Medicine medicine = Medicine.builder()
                .name(request.name())
                .unit(request.unit())
                .description(request.description())
                .price(request.price())
                .active(true)
                .build();

        return medicineRepository.save(medicine);
    }

    public List<Medicine> findAllActive() {
        return medicineRepository.findByActiveTrue()
                .stream()
                .sorted(Comparator.comparing(Medicine::getId))
                .toList();
    }

    public Medicine findById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy thuốc"));
    }

    public Medicine update(Long id, MedicineRequest request) {
        Medicine medicine = findById(id);

        medicine.setName(request.name());
        medicine.setUnit(request.unit());
        medicine.setDescription(request.description());
        medicine.setPrice(request.price());

        return medicineRepository.save(medicine);
    }

    public void delete(Long id) {
        Medicine medicine = findById(id);
        medicine.setActive(false);

        medicineRepository.save(medicine);
    }
}
