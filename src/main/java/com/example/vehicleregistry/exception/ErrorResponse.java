package com.example.vehicleregistry.exception;

import java.time.LocalDateTime;

public record ErrorResponse(

        LocalDateTime timestamp,

        Integer status,

        String message,

        String path
) {
}