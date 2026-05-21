package com.example.vehicleregistry.service.impl;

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
import com.example.vehicleregistry.service.VehicleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    private static final Logger log = LoggerFactory.getLogger(VehicleServiceImpl.class);

    private final VehicleRepository vehicleRepository;
    private final OwnershipRecordRepository ownershipRecordRepository;

    public VehicleServiceImpl(
            VehicleRepository vehicleRepository,
            OwnershipRecordRepository ownershipRecordRepository
    ) {
        this.vehicleRepository = vehicleRepository;
        this.ownershipRecordRepository = ownershipRecordRepository;
    }

    @Override
    @Transactional
    public ApiResponse registerVehicle(RegisterVehicleRequest request) {

        log.info("Registruojama transporto priemonė, numeriai: {}", request.plateNo());

        validateUniquePlateNumber(request.plateNo());

        Vehicle vehicle = new Vehicle(
                request.plateNo(),
                request.make(),
                request.model(),
                request.year()
        );

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        OwnershipRecord ownershipRecord = buildOwnershipRecord(
                savedVehicle,
                request.ownerName(),
                request.ownerSurname(),
                request.ownerLegalName(),
                request.ownerCode()
        );

        ownershipRecordRepository.save(ownershipRecord);

        log.info("Transporto priemonė sėkmingai užregistruota, ID: {}, savininko kodas: {}",
                savedVehicle.getId(), request.ownerCode());

        return new ApiResponse(
                "Transporto priemonė sėkmingai užregistruota",
                savedVehicle.getId()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponse> getVehicles(Pageable pageable) {

        log.debug("Gaunamas transporto priemonių sąrašas, puslapis: {}, dydis: {}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<Vehicle> vehicles = vehicleRepository.findAllByActiveTrue(pageable);

        log.debug("Rasta {} aktyvių transporto priemonių", vehicles.getTotalElements());

        List<Long> vehicleIds = vehicles.map(Vehicle::getId).toList();

        Map<Long, OwnershipRecord> ownersByVehicleId = ownershipRecordRepository
                .findByVehicleIdInAndActiveTrue(vehicleIds)
                .stream()
                .collect(Collectors.toMap(o -> o.getVehicle().getId(), o -> o));

        return vehicles.map(vehicle -> {
            OwnershipRecord owner = ownersByVehicleId.get(vehicle.getId());
            return toResponse(vehicle, owner);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicle(Long vehicleId) {

        log.debug("Ieškoma transporto priemonė, ID: {}", vehicleId);

        Vehicle vehicle = vehicleRepository.findByIdAndActiveTrue(vehicleId)
                .orElseThrow(() -> {
                    log.warn("Transporto priemonė nerasta, ID: {}", vehicleId);
                    return new VehicleNotFoundException(vehicleId);
                });

        OwnershipRecord owner = ownershipRecordRepository
                .findByVehicleIdAndActiveTrue(vehicleId)
                .orElseThrow(() -> {
                    log.warn("Aktyvus savininkas nerastas, transporto priemonė ID: {}", vehicleId);
                    return new OwnerNotFoundException(vehicleId);
                });

        log.debug("Transporto priemonė rasta, numeriai: {}", vehicle.getPlateNo());

        return toResponse(vehicle, owner);
    }

    @Override
    @Transactional
    public ApiResponse transferOwnership(
            Long vehicleId,
            TransferOwnerRequest request
    ) {

        log.info("Keičiamas savininkas, transporto priemonė ID: {}", vehicleId);

        Vehicle vehicle = vehicleRepository.findByIdAndActiveTrue(vehicleId)
                .orElseThrow(() -> {
                    log.warn("Transporto priemonė nerasta savininkystės perleidimui, ID: {}", vehicleId);
                    return new VehicleNotFoundException(vehicleId);
                });

        OwnershipRecord currentOwner = ownershipRecordRepository
                .findByVehicleIdAndActiveTrue(vehicleId)
                .orElseThrow(() -> {
                    log.warn("Aktyvus savininkas nerastas savininkystės perleidimui, transporto priemonė ID: {}", vehicleId);
                    return new OwnerNotFoundException(vehicleId);
                });

        log.debug("Senas savininkas deaktyvuojamas, kodas: {}", currentOwner.getOwnerCode());

        /*
         * Seną savininką pažymime kaip neaktyvų.
         * Tokiu būdu išsaugoma istorija.
         */
        currentOwner.deactivate();
        ownershipRecordRepository.save(currentOwner);

        OwnershipRecord newOwner = buildOwnershipRecord(
                vehicle,
                request.newOwnerName(),
                request.newOwnerSurname(),
                request.newOwnerLegalName(),
                request.newOwnerCode()
        );

        ownershipRecordRepository.save(newOwner);

        log.info("Savininkystė sėkmingai perleista, transporto priemonė ID: {}, naujas savininko kodas: {}",
                vehicleId, request.newOwnerCode());

        return new ApiResponse(
                "Transporto priemonės savininkystė sėkmingai perleista",
                vehicleId
        );
    }

    @Override
    @Transactional
    public ApiResponse deleteVehicle(Long vehicleId) {

        log.info("Šalinama transporto priemonė, ID: {}", vehicleId);

        Vehicle vehicle = vehicleRepository.findByIdAndActiveTrue(vehicleId)
                .orElseThrow(() -> {
                    log.warn("Transporto priemonė nerasta šalinimui, ID: {}", vehicleId);
                    return new VehicleNotFoundException(vehicleId);
                });

        vehicle.deactivate();
        vehicleRepository.save(vehicle);

        log.info("Transporto priemonė sėkmingai pašalinta, ID: {}, numeriai: {}",
                vehicleId, vehicle.getPlateNo());

        return new ApiResponse(
                "Transporto priemonė sėkmingai pašalinta",
                vehicleId
        );
    }

    private void validateUniquePlateNumber(String plateNo) {

        if (vehicleRepository.existsByPlateNoAndActiveTrue(plateNo)) {
            log.warn("Bandymas registruoti jau egzistuojančius numerius: {}", plateNo);
            throw new DuplicatePlateNumberException(plateNo);
        }
    }

    /**
     * Pagal pateiktus duomenis nustatome
     * ar savininkas yra fizinis ar juridinis asmuo.
     */
    private OwnershipRecord buildOwnershipRecord(
            Vehicle vehicle,
            String ownerName,
            String ownerSurname,
            String ownerLegalName,
            String ownerCode
    ) {

        OwnerType ownerType = ownerLegalName != null && !ownerLegalName.isBlank()
                ? OwnerType.COMPANY
                : OwnerType.PERSON;

        log.debug("Kuriamas savininko įrašas, tipas: {}, kodas: {}", ownerType, ownerCode);

        return new OwnershipRecord(
                vehicle,
                ownerType,
                ownerName,
                ownerSurname,
                ownerLegalName,
                ownerCode
        );
    }

    private VehicleResponse toResponse(Vehicle vehicle, OwnershipRecord owner) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getPlateNo(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getVehicleYear(),
                owner != null ? owner.getOwnerName() : null,
                owner != null ? owner.getOwnerSurname() : null,
                owner != null ? owner.getOwnerLegalName() : null,
                owner != null ? owner.getOwnerCode() : null
        );
    }
}