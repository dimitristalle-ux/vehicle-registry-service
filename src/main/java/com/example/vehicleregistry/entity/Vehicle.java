package com.example.vehicleregistry.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Valstybinis numeris turi būti unikalus.
     */
    @Column(nullable = false, unique = true)
    private String plateNo;

    @Column(nullable = false)
    private String make;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private Integer vehicleYear;

    /**
     * Soft delete flag.
     */
    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL)
    private List<OwnershipRecord> ownershipRecords = new ArrayList<>();

    public Vehicle() {
    }

    public Vehicle(
            String plateNo,
            String make,
            String model,
            Integer vehicleYear
    ) {
        this.plateNo = plateNo;
        this.make = make;
        this.model = model;
        this.vehicleYear = vehicleYear;
    }

    public Long getId() {
        return id;
    }

    public String getPlateNo() {
        return plateNo;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public Integer getVehicleYear() {
        return vehicleYear;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public List<OwnershipRecord> getOwnershipRecords() {
        return ownershipRecords;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}