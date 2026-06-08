package com.miniproject.service;

import com.miniproject.dto.MedicineRequest;
import com.miniproject.entity.Medicine;
import com.miniproject.repository.MedicineRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicineServiceTest {

    @Mock
    private MedicineRepository medicineRepository;

    @InjectMocks
    private MedicineService medicineService;

    @Test
    void create_shouldReturnSavedMedicine() {
        MedicineRequest request = new MedicineRequest(
                "Paracetamol",
                "viên",
                "Giảm đau",
                BigDecimal.valueOf(2500)
        );

        Medicine saved = Medicine.builder()
                .id(1L)
                .name("Paracetamol")
                .unit("viên")
                .description("Giảm đau")
                .price(BigDecimal.valueOf(2500))
                .active(true)
                .build();

        when(medicineRepository.save(any(Medicine.class))).thenReturn(saved);

        Medicine result = medicineService.create(request);

        assertEquals(1L, result.getId());
        assertEquals("Paracetamol", result.getName());
        verify(medicineRepository).save(any(Medicine.class));
    }

    @Test
    void findById_whenNotFound_shouldThrowException() {
        when(medicineRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> medicineService.findById(99L));
    }
}
