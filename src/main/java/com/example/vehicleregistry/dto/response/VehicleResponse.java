package com.example.vehicleregistry.dto.response;

public record VehicleResponse(

        Long vehicleId,

        String plateNo,

        String make,

        String model,

        Integer year,

        String ownerName,

        String ownerSurname,

        String ownerLegalName,

        String ownerCode
) {
}