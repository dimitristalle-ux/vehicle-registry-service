package com.example.vehicleregistry.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TransferOwnerRequest(

        String newOwnerName,

        String newOwnerSurname,

        String newOwnerLegalName,

        @NotBlank(message = "Owner code is required")
        String newOwnerCode
) {
}