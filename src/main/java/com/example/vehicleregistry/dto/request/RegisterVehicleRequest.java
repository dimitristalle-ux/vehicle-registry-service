package com.example.vehicleregistry.dto.request;

import jakarta.validation.constraints.*;

public record RegisterVehicleRequest(

        @Pattern(
                regexp = "^[A-Z0-9]{3,10}$",
                message = "Invalid plate number format"
        )
        @NotBlank(message = "Plate number is required")
        String plateNo,

        @NotBlank(message = "Make is required")
        String make,

        @NotBlank(message = "Model is required")
        String model,

        @NotNull(message = "Year is required")
        @Min(value = 1900)
        @Max(value = 2100)
        Integer year,

        String ownerName,

        String ownerSurname,

        String ownerLegalName,

        @NotBlank(message = "Owner code is required")
        String ownerCode
) {
}