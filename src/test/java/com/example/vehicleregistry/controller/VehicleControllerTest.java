package com.example.vehicleregistry.controller;

import com.example.vehicleregistry.dto.request.RegisterVehicleRequest;
import com.example.vehicleregistry.service.VehicleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VehicleController.class)
class VehicleControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Resource
    private MockMvc mockMvc;
    @MockitoBean
    private VehicleService vehicleService;

    @Test
    @WithMockUser
    void shouldReturnBadRequestWhenPlateNumberInvalid() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "",
                "Toyota",
                "Corolla",
                2020,
                "Jonas",
                "Petrauskas",
                null,
                "39601010000"
        );

        mockMvc.perform(
                        post("/api/v1/vehicles/register")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }
}