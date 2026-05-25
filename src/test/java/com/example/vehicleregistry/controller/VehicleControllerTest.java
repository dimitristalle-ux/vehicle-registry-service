package com.example.vehicleregistry.controller;

import com.example.vehicleregistry.dto.request.RegisterVehicleRequest;
import com.example.vehicleregistry.dto.request.TransferOwnerRequest;
import com.example.vehicleregistry.dto.response.ApiResponse;
import com.example.vehicleregistry.dto.response.VehicleResponse;
import com.example.vehicleregistry.exception.DuplicatePlateNumberException;
import com.example.vehicleregistry.exception.OwnerNotFoundException;
import com.example.vehicleregistry.exception.VehicleNotFoundException;
import com.example.vehicleregistry.service.VehicleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VehicleController.class)
class VehicleControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Resource private MockMvc mockMvc;
    @MockitoBean private VehicleService vehicleService;

    // ─── POST /register ────────────────────────────────────────────────────────

    @Test @WithMockUser
    void shouldRegisterVehicleSuccessfully() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 2020,
                "Jonas", "Petrauskas", null, "39601010000");
        when(vehicleService.registerVehicle(any())).thenReturn(
                new ApiResponse("Transporto priemonė sėkmingai užregistruota", 1L));

        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transporto priemonė sėkmingai užregistruota"))
                .andExpect(jsonPath("$.vehicleId").value(1));
    }

    @Test @WithMockUser
    void shouldRegisterVehicleWithCompanyOwner() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "XYZ999", "BMW", "X5", 2022,
                null, null, "UAB Logistika", "302500001");
        when(vehicleService.registerVehicle(any())).thenReturn(
                new ApiResponse("Transporto priemonė sėkmingai užregistruota", 2L));

        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleId").value(2));
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenPlateNumberIsBlank() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "", "Toyota", "Corolla", 2020, "Jonas", "Petrauskas", null, "39601010000");
        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenPlateNumberFormatInvalid() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ab-123!", "Toyota", "Corolla", 2020, "Jonas", "Petrauskas", null, "39601010000");
        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenMakeIsBlank() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "", "Corolla", 2020, "Jonas", "Petrauskas", null, "39601010000");
        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenModelIsBlank() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "", 2020, "Jonas", "Petrauskas", null, "39601010000");
        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenOwnerCodeIsBlank() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 2020, "Jonas", "Petrauskas", null, "");
        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenYearTooOld() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 1800, "Jonas", "Petrauskas", null, "39601010000");
        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenYearTooFarInFuture() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 2200, "Jonas", "Petrauskas", null, "39601010000");
        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestOnDuplicatePlate() throws Exception {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 2020, "Jonas", "Petrauskas", null, "39601010000");
        when(vehicleService.registerVehicle(any())).thenThrow(new DuplicatePlateNumberException("ABC123"));

        mockMvc.perform(post("/api/v1/vehicles/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ─── GET /{vehicleId} ──────────────────────────────────────────────────────

    @Test @WithMockUser
    void shouldGetVehicleSuccessfully() throws Exception {
        when(vehicleService.getVehicle(1L)).thenReturn(new VehicleResponse(
                1L, "ABC123", "Toyota", "Corolla", 2020,
                "Jonas", "Petrauskas", null, "39601010000"));

        mockMvc.perform(get("/api/v1/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plateNo").value("ABC123"))
                .andExpect(jsonPath("$.make").value("Toyota"))
                .andExpect(jsonPath("$.ownerName").value("Jonas"))
                .andExpect(jsonPath("$.ownerCode").value("39601010000"));
    }

    @Test @WithMockUser
    void shouldGetVehicleWithCompanyOwner() throws Exception {
        when(vehicleService.getVehicle(2L)).thenReturn(new VehicleResponse(
                2L, "XYZ999", "BMW", "X5", 2022,
                null, null, "UAB Logistika", "302500001"));

        mockMvc.perform(get("/api/v1/vehicles/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerLegalName").value("UAB Logistika"));
    }

    @Test @WithMockUser
    void shouldReturn404WhenVehicleNotFound() throws Exception {
        when(vehicleService.getVehicle(99L)).thenThrow(new VehicleNotFoundException(99L));

        mockMvc.perform(get("/api/v1/vehicles/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test @WithMockUser
    void shouldReturn404WhenOwnerNotFound() throws Exception {
        when(vehicleService.getVehicle(1L)).thenThrow(new OwnerNotFoundException(1L));

        mockMvc.perform(get("/api/v1/vehicles/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ─── GET / ─────────────────────────────────────────────────────────────────

    @Test @WithMockUser
    void shouldGetVehiclesPageSuccessfully() throws Exception {
        when(vehicleService.getVehicles(any())).thenReturn(new PageImpl<>(List.of(
                new VehicleResponse(1L, "ABC123", "Toyota", "Corolla", 2020,
                        "Jonas", "Petrauskas", null, "39601010000"))));

        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].plateNo").value("ABC123"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test @WithMockUser
    void shouldReturnEmptyPageWhenNoVehicles() throws Exception {
        when(vehicleService.getVehicles(any())).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    // ─── POST /{vehicleId}/transfer-owner ──────────────────────────────────────

    @Test @WithMockUser
    void shouldTransferOwnershipToPerson() throws Exception {
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "49901010000");
        when(vehicleService.transferOwnership(eq(1L), any())).thenReturn(
                new ApiResponse("Transporto priemonės savininkystė sėkmingai perleista", 1L));

        mockMvc.perform(post("/api/v1/vehicles/1/transfer-owner").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleId").value(1));
    }

    @Test @WithMockUser
    void shouldTransferOwnershipToCompany() throws Exception {
        TransferOwnerRequest request = new TransferOwnerRequest(null, null, "UAB Naujas", "302500002");
        when(vehicleService.transferOwnership(eq(1L), any())).thenReturn(
                new ApiResponse("Transporto priemonės savininkystė sėkmingai perleista", 1L));

        mockMvc.perform(post("/api/v1/vehicles/1/transfer-owner").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test @WithMockUser
    void shouldReturnBadRequestWhenTransferOwnerCodeIsBlank() throws Exception {
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "");
        mockMvc.perform(post("/api/v1/vehicles/1/transfer-owner").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test @WithMockUser
    void shouldReturn404WhenTransferringMissingVehicle() throws Exception {
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "49901010000");
        when(vehicleService.transferOwnership(eq(99L), any())).thenThrow(new VehicleNotFoundException(99L));

        mockMvc.perform(post("/api/v1/vehicles/99/transfer-owner").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test @WithMockUser
    void shouldReturn404WhenTransferringWithNoActiveOwner() throws Exception {
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "49901010000");
        when(vehicleService.transferOwnership(eq(1L), any())).thenThrow(new OwnerNotFoundException(1L));

        mockMvc.perform(post("/api/v1/vehicles/1/transfer-owner").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─── DELETE /{vehicleId} ───────────────────────────────────────────────────

    @Test @WithMockUser
    void shouldDeleteVehicleSuccessfully() throws Exception {
        when(vehicleService.deleteVehicle(1L)).thenReturn(
                new ApiResponse("Transporto priemonė sėkmingai pašalinta", 1L));

        mockMvc.perform(delete("/api/v1/vehicles/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transporto priemonė sėkmingai pašalinta"))
                .andExpect(jsonPath("$.vehicleId").value(1));
    }

    @Test @WithMockUser
    void shouldReturn404WhenDeletingMissingVehicle() throws Exception {
        when(vehicleService.deleteVehicle(99L)).thenThrow(new VehicleNotFoundException(99L));

        mockMvc.perform(delete("/api/v1/vehicles/99").with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}