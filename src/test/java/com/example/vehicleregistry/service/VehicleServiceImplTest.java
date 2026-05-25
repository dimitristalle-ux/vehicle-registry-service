package com.example.vehicleregistry.service;

import com.example.vehicleregistry.dto.request.RegisterVehicleRequest;
import com.example.vehicleregistry.dto.request.TransferOwnerRequest;
import com.example.vehicleregistry.dto.response.ApiResponse;
import com.example.vehicleregistry.dto.response.VehicleResponse;
import com.example.vehicleregistry.entity.OwnerType;
import com.example.vehicleregistry.entity.OwnershipRecord;
import com.example.vehicleregistry.entity.Vehicle;
import com.example.vehicleregistry.exception.DuplicatePlateNumberException;
import com.example.vehicleregistry.exception.OwnerNotFoundException;
import com.example.vehicleregistry.exception.VehicleNotFoundException;
import com.example.vehicleregistry.repository.OwnershipRecordRepository;
import com.example.vehicleregistry.repository.VehicleRepository;
import com.example.vehicleregistry.service.impl.VehicleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehicleServiceImplTest {

    @Mock private VehicleRepository vehicleRepository;
    @Mock private OwnershipRecordRepository ownershipRecordRepository;
    @InjectMocks private VehicleServiceImpl vehicleService;

    @BeforeEach
    void setup() { MockitoAnnotations.openMocks(this); }

    // ─── registerVehicle ───────────────────────────────────────────────────────

    @Test
    void shouldRegisterVehicleSuccessfully() {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 2020,
                "Jonas", "Petrauskas", null, "39601010000");

        when(vehicleRepository.existsByPlateNoAndActiveTrue("ABC123")).thenReturn(false);
        when(vehicleRepository.save(any())).thenReturn(new Vehicle("ABC123", "Toyota", "Corolla", 2020));

        ApiResponse response = vehicleService.registerVehicle(request);

        assertEquals("Transporto priemonė sėkmingai užregistruota", response.message());
        verify(vehicleRepository).save(any(Vehicle.class));
        verify(ownershipRecordRepository).save(any(OwnershipRecord.class));
    }

    @Test
    void shouldRegisterVehicleWithPersonOwnerType() {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 2020,
                "Jonas", "Petrauskas", null, "39601010000");

        when(vehicleRepository.existsByPlateNoAndActiveTrue("ABC123")).thenReturn(false);
        when(vehicleRepository.save(any())).thenReturn(new Vehicle("ABC123", "Toyota", "Corolla", 2020));

        vehicleService.registerVehicle(request);

        ArgumentCaptor<OwnershipRecord> captor = ArgumentCaptor.forClass(OwnershipRecord.class);
        verify(ownershipRecordRepository).save(captor.capture());
        assertEquals(OwnerType.PERSON, captor.getValue().getOwnerType());
        assertEquals("Jonas", captor.getValue().getOwnerName());
        assertNull(captor.getValue().getOwnerLegalName());
    }

    @Test
    void shouldRegisterVehicleWithCompanyOwnerType() {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "XYZ999", "BMW", "X5", 2022,
                null, null, "UAB Logistika", "302500001");

        when(vehicleRepository.existsByPlateNoAndActiveTrue("XYZ999")).thenReturn(false);
        when(vehicleRepository.save(any())).thenReturn(new Vehicle("XYZ999", "BMW", "X5", 2022));

        vehicleService.registerVehicle(request);

        ArgumentCaptor<OwnershipRecord> captor = ArgumentCaptor.forClass(OwnershipRecord.class);
        verify(ownershipRecordRepository).save(captor.capture());
        assertEquals(OwnerType.COMPANY, captor.getValue().getOwnerType());
        assertEquals("UAB Logistika", captor.getValue().getOwnerLegalName());
        assertNull(captor.getValue().getOwnerName());
    }

    @Test
    void shouldThrowExceptionWhenPlateAlreadyExists() {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "ABC123", "Toyota", "Corolla", 2020,
                "Jonas", "Petrauskas", null, "39601010000");

        when(vehicleRepository.existsByPlateNoAndActiveTrue("ABC123")).thenReturn(true);

        assertThrows(DuplicatePlateNumberException.class, () -> vehicleService.registerVehicle(request));
        verify(vehicleRepository, never()).save(any());
        verify(ownershipRecordRepository, never()).save(any());
    }

    // ─── getVehicle ────────────────────────────────────────────────────────────

    @Test
    void shouldGetVehicleSuccessfully() {
        Vehicle vehicle = new Vehicle("ABC123", "Toyota", "Corolla", 2020);
        OwnershipRecord owner = new OwnershipRecord(
                vehicle, OwnerType.PERSON, "Jonas", "Petrauskas", null, "39601010000");

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(1L)).thenReturn(Optional.of(owner));

        VehicleResponse response = vehicleService.getVehicle(1L);

        assertEquals("ABC123", response.plateNo());
        assertEquals("Toyota", response.make());
        assertEquals("Jonas", response.ownerName());
        assertEquals("39601010000", response.ownerCode());
    }

    @Test
    void shouldGetVehicleWithCompanyOwner() {
        Vehicle vehicle = new Vehicle("XYZ999", "BMW", "X5", 2022);
        OwnershipRecord owner = new OwnershipRecord(
                vehicle, OwnerType.COMPANY, null, null, "UAB Logistika", "302500001");

        when(vehicleRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(2L)).thenReturn(Optional.of(owner));

        VehicleResponse response = vehicleService.getVehicle(2L);

        assertEquals("UAB Logistika", response.ownerLegalName());
        assertNull(response.ownerName());
    }

    @Test
    void shouldThrowVehicleNotFoundWhenGettingMissingVehicle() {
        when(vehicleRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThrows(VehicleNotFoundException.class, () -> vehicleService.getVehicle(99L));
        verify(ownershipRecordRepository, never()).findByVehicleIdAndActiveTrue(any());
    }

    @Test
    void shouldThrowOwnerNotFoundWhenVehicleHasNoActiveOwner() {
        Vehicle vehicle = new Vehicle("ABC123", "Toyota", "Corolla", 2020);

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(1L)).thenReturn(Optional.empty());

        assertThrows(OwnerNotFoundException.class, () -> vehicleService.getVehicle(1L));
    }

    // ─── getVehicles ───────────────────────────────────────────────────────────

    @Test
    void shouldReturnPagedVehicles() {
        Vehicle vehicle = new Vehicle("ABC123", "Toyota", "Corolla", 2020);
        Pageable pageable = PageRequest.of(0, 10);

        when(vehicleRepository.findAllByActiveTrue(pageable)).thenReturn(new PageImpl<>(List.of(vehicle)));
        when(ownershipRecordRepository.findByVehicleIdInAndActiveTrue(anyList())).thenReturn(List.of());

        Page<VehicleResponse> result = vehicleService.getVehicles(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("ABC123", result.getContent().get(0).plateNo());
    }

    @Test
    void shouldReturnEmptyPageWhenNoVehicles() {
        Pageable pageable = PageRequest.of(0, 10);

        when(vehicleRepository.findAllByActiveTrue(pageable)).thenReturn(Page.empty());
        when(ownershipRecordRepository.findByVehicleIdInAndActiveTrue(anyList())).thenReturn(List.of());

        assertTrue(vehicleService.getVehicles(pageable).isEmpty());
    }

    // ─── transferOwnership ─────────────────────────────────────────────────────

    @Test
    void shouldTransferOwnershipSuccessfully() {
        Vehicle vehicle = new Vehicle("ABC123", "Toyota", "Corolla", 2020);
        OwnershipRecord currentOwner = mock(OwnershipRecord.class);
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "49901010000");

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(1L)).thenReturn(Optional.of(currentOwner));

        ApiResponse response = vehicleService.transferOwnership(1L, request);

        assertEquals("Transporto priemonės savininkystė sėkmingai perleista", response.message());
        assertEquals(1L, response.vehicleId());
        verify(currentOwner).deactivate();
        verify(ownershipRecordRepository, times(2)).save(any());
    }

    @Test
    void shouldTransferOwnershipFromPersonToCompany() {
        Vehicle vehicle = new Vehicle("ABC123", "Toyota", "Corolla", 2020);
        OwnershipRecord currentOwner = new OwnershipRecord(
                vehicle, OwnerType.PERSON, "Jonas", "Petrauskas", null, "39601010000");
        TransferOwnerRequest request = new TransferOwnerRequest(
                null, null, "UAB Naujas Savininkas", "302500002");

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(1L)).thenReturn(Optional.of(currentOwner));

        vehicleService.transferOwnership(1L, request);

        ArgumentCaptor<OwnershipRecord> captor = ArgumentCaptor.forClass(OwnershipRecord.class);
        verify(ownershipRecordRepository, times(2)).save(captor.capture());
        OwnershipRecord newOwner = captor.getAllValues().get(1);
        assertEquals(OwnerType.COMPANY, newOwner.getOwnerType());
        assertEquals("UAB Naujas Savininkas", newOwner.getOwnerLegalName());
        assertNull(newOwner.getOwnerName());
    }

    @Test
    void shouldTransferOwnershipFromCompanyToPerson() {
        Vehicle vehicle = new Vehicle("XYZ999", "BMW", "X5", 2022);
        OwnershipRecord currentOwner = new OwnershipRecord(
                vehicle, OwnerType.COMPANY, null, null, "UAB Senas", "302500001");
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "49901010000");

        when(vehicleRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(2L)).thenReturn(Optional.of(currentOwner));

        vehicleService.transferOwnership(2L, request);

        ArgumentCaptor<OwnershipRecord> captor = ArgumentCaptor.forClass(OwnershipRecord.class);
        verify(ownershipRecordRepository, times(2)).save(captor.capture());
        OwnershipRecord newOwner = captor.getAllValues().get(1);
        assertEquals(OwnerType.PERSON, newOwner.getOwnerType());
        assertEquals("Petras", newOwner.getOwnerName());
        assertNull(newOwner.getOwnerLegalName());
    }

    @Test
    void shouldTransferOwnershipFromCompanyToCompany() {
        Vehicle vehicle = new Vehicle("XYZ999", "BMW", "X5", 2022);
        OwnershipRecord currentOwner = new OwnershipRecord(
                vehicle, OwnerType.COMPANY, null, null, "UAB Senas", "302500001");
        TransferOwnerRequest request = new TransferOwnerRequest(null, null, "UAB Naujas", "302500002");

        when(vehicleRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(2L)).thenReturn(Optional.of(currentOwner));

        vehicleService.transferOwnership(2L, request);

        ArgumentCaptor<OwnershipRecord> captor = ArgumentCaptor.forClass(OwnershipRecord.class);
        verify(ownershipRecordRepository, times(2)).save(captor.capture());
        OwnershipRecord newOwner = captor.getAllValues().get(1);
        assertEquals(OwnerType.COMPANY, newOwner.getOwnerType());
        assertEquals("UAB Naujas", newOwner.getOwnerLegalName());
    }

    @Test
    void shouldThrowVehicleNotFoundWhenTransferringMissingVehicle() {
        when(vehicleRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "49901010000");

        assertThrows(VehicleNotFoundException.class, () -> vehicleService.transferOwnership(99L, request));
        verify(ownershipRecordRepository, never()).save(any());
    }

    @Test
    void shouldThrowOwnerNotFoundWhenTransferringWithNoActiveOwner() {
        Vehicle vehicle = new Vehicle("ABC123", "Toyota", "Corolla", 2020);
        TransferOwnerRequest request = new TransferOwnerRequest("Petras", "Petraitis", null, "49901010000");

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(vehicle));
        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(1L)).thenReturn(Optional.empty());

        assertThrows(OwnerNotFoundException.class, () -> vehicleService.transferOwnership(1L, request));
        verify(ownershipRecordRepository, never()).save(any());
    }

    // ─── deleteVehicle ─────────────────────────────────────────────────────────

    @Test
    void shouldDeleteVehicleSuccessfully() {
        Vehicle vehicle = new Vehicle("ABC123", "Toyota", "Corolla", 2020);
        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(vehicle));

        ApiResponse response = vehicleService.deleteVehicle(1L);

        assertEquals("Transporto priemonė sėkmingai pašalinta", response.message());
        assertFalse(vehicle.isActive());
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void shouldThrowExceptionWhenDeletingMissingVehicle() {
        when(vehicleRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThrows(VehicleNotFoundException.class, () -> vehicleService.deleteVehicle(99L));
        verify(vehicleRepository, never()).save(any());
    }
}