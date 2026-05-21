package com.example.vehicleregistry.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ownership_records")
public class OwnershipRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Ryšys su transporto priemone.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OwnerType ownerType;

    private String ownerName;

    private String ownerSurname;

    private String ownerLegalName;

    @Column(nullable = false)
    private String ownerCode;

    /**
     * Aktyvus savininkas.
     */
    @Column(nullable = false)
    private boolean active = true;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    public OwnershipRecord() {
    }

    public OwnershipRecord(
            Vehicle vehicle,
            OwnerType ownerType,
            String ownerName,
            String ownerSurname,
            String ownerLegalName,
            String ownerCode
    ) {
        this.vehicle = vehicle;
        this.ownerType = ownerType;
        this.ownerName = ownerName;
        this.ownerSurname = ownerSurname;
        this.ownerLegalName = ownerLegalName;
        this.ownerCode = ownerCode;
        this.startDate = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public OwnerType getOwnerType() {
        return ownerType;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getOwnerSurname() {
        return ownerSurname;
    }

    public String getOwnerLegalName() {
        return ownerLegalName;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
        this.endDate = LocalDateTime.now();
    }
}