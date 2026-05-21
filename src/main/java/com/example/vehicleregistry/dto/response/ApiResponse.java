package com.example.vehicleregistry.dto.response;

public record ApiResponse(
        String message,
        Long vehicleId
) {
}