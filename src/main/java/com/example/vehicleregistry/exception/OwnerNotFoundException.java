package com.example.vehicleregistry.exception;

public class OwnerNotFoundException extends RuntimeException {

    public OwnerNotFoundException(Long vehicleId) {
        super("Aktyvus savininkas nerastas transporto priemonei: " + vehicleId);
    }
}