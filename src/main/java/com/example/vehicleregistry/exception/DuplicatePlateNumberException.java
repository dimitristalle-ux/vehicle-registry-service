package com.example.vehicleregistry.exception;

public class DuplicatePlateNumberException extends RuntimeException {

    public DuplicatePlateNumberException(String plateNo) {
        super("Transporto priemonė su šiais numeriais jau egzistuoja");
    }
}