package com.example.vehicleregistry.service;

import com.example.vehicleregistry.dto.request.RegisterVehicleRequest;
import com.example.vehicleregistry.dto.request.TransferOwnerRequest;
import com.example.vehicleregistry.dto.response.ApiResponse;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private OwnershipRecordRepository ownershipRecordRepository;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldRegisterVehicleSuccessfully() {

        RegisterVehicleRequest request =
                new RegisterVehicleRequest(
                        "ABC123",
                        "Toyota",
                        "Corolla",
                        2020,
                        "Jonas",
                        "Petrauskas",
                        null,
                        "39601010000"
                );

        when(vehicleRepository.existsByPlateNoAndActiveTrue("ABC123"))
                .thenReturn(false);

        Vehicle savedVehicle =
                new Vehicle(
                        "ABC123",
                        "Toyota",
                        "Corolla",
                        2020
                );

        when(vehicleRepository.save(any(Vehicle.class)))
                .thenReturn(savedVehicle);

        ApiResponse response =
                vehicleService.registerVehicle(request);

        assertEquals(
                "Transporto priemonė sėkmingai užregistruota",
                response.message()
        );

        verify(vehicleRepository).save(any(Vehicle.class));
        verify(ownershipRecordRepository).save(any(OwnershipRecord.class));
    }

    @Test
    void shouldThrowExceptionWhenPlateAlreadyExists() {

        RegisterVehicleRequest request =
                new RegisterVehicleRequest(
                        "ABC123",
                        "Toyota",
                        "Corolla",
                        2020,
                        "Jonas",
                        "Petrauskas",
                        null,
                        "39601010000"
                );

        when(vehicleRepository.existsByPlateNoAndActiveTrue("ABC123"))
                .thenReturn(true);

        assertThrows(
                DuplicatePlateNumberException.class,
                () -> vehicleService.registerVehicle(request)
        );
    }

    @Test
    void shouldDeleteVehicleSuccessfully() {

        Vehicle vehicle =
                new Vehicle(
                        "ABC123",
                        "Toyota",
                        "Corolla",
                        2020
                );

        when(vehicleRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(vehicle));

        ApiResponse response =
                vehicleService.deleteVehicle(1L);

        assertEquals(
                "Transporto priemonė sėkmingai pašalinta",
                response.message()
        );

        assertFalse(vehicle.isActive());

        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void shouldThrowExceptionWhenDeletingMissingVehicle() {

        when(vehicleRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                VehicleNotFoundException.class,
                () -> vehicleService.deleteVehicle(1L)
        );
    }

    @Test
    void shouldTransferOwnershipSuccessfully() {

        Vehicle vehicle =
                new Vehicle(
                        "ABC123",
                        "Toyota",
                        "Corolla",
                        2020
                );

        OwnershipRecord currentOwner =
                mock(OwnershipRecord.class);

        TransferOwnerRequest request =
                new TransferOwnerRequest(
                        "Petras",
                        "Petraitis",
                        null,
                        "49901010000"
                );

        when(vehicleRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(vehicle));

        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(1L))
                .thenReturn(Optional.of(currentOwner));

        ApiResponse response =
                vehicleService.transferOwnership(1L, request);

        assertEquals(
                "Transporto priemonės savininkystė sėkmingai perleista",
                response.message()
        );

        verify(currentOwner).deactivate();

        verify(ownershipRecordRepository, times(2))
                .save(any());
    }

    @Test
    void shouldThrowExceptionWhenOwnerNotFound() {

        Vehicle vehicle =
                new Vehicle(
                        "ABC123",
                        "Toyota",
                        "Corolla",
                        2020
                );

        when(vehicleRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(vehicle));

        when(ownershipRecordRepository.findByVehicleIdAndActiveTrue(1L))
                .thenReturn(Optional.empty());

        TransferOwnerRequest request =
                new TransferOwnerRequest(
                        "Petras",
                        "Petraitis",
                        null,
                        "49901010000"
                );

        assertThrows(
                OwnerNotFoundException.class,
                () -> vehicleService.transferOwnership(1L, request)
        );
    }
}