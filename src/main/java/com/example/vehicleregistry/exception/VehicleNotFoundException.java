package com.example.vehicleregistry.exception;

public class VehicleNotFoundException extends RuntimeException {

    public VehicleNotFoundException(Long vehicleId) {
        super("Transporto priemonė nerasta. ID: " + vehicleId);
    }
}