package com.example.vehicleregistry.repository;

import com.example.vehicleregistry.entity.OwnershipRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OwnershipRecordRepository extends JpaRepository<OwnershipRecord, Long> {

    Optional<OwnershipRecord> findByVehicleIdAndActiveTrue(Long vehicleId);
    List<OwnershipRecord> findByVehicleIdInAndActiveTrue(List<Long> vehicleIds);
}