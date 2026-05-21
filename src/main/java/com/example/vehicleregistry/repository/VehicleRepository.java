package com.example.vehicleregistry.repository;

import com.example.vehicleregistry.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByPlateNoAndActiveTrue(String plateNo);

    Optional<Vehicle> findByIdAndActiveTrue(Long id);

    Page<Vehicle> findAllByActiveTrue(Pageable pageable);
}