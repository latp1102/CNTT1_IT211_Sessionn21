package com.miniproject.controller;

import com.miniproject.dto.MedicineRequest;
import com.miniproject.entity.Medicine;
import com.miniproject.service.MedicineService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class MedicineControllerTest {

    private final MedicineService medicineService = mock(MedicineService.class);
    private final MedicineController medicineController = new MedicineController(medicineService);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(medicineController).build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void createMedicine_success() throws Exception {
        MedicineRequest request = new MedicineRequest(
                "Vitamin C",
                "viên",
                "Bổ sung vitamin",
                BigDecimal.valueOf(1500)
        );

        Medicine response = Medicine.builder()
                .id(1L)
                .name("Vitamin C")
                .unit("viên")
                .description("Bổ sung vitamin")
                .price(BigDecimal.valueOf(1500))
                .active(true)
                .build();

        when(medicineService.create(any(MedicineRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/medicines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Vitamin C"));
    }
}
