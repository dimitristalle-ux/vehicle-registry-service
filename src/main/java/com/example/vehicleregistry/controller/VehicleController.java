package com.example.vehicleregistry.controller;

import com.example.vehicleregistry.dto.request.RegisterVehicleRequest;
import com.example.vehicleregistry.dto.request.TransferOwnerRequest;
import com.example.vehicleregistry.dto.response.ApiResponse;
import com.example.vehicleregistry.dto.response.VehicleResponse;
import com.example.vehicleregistry.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Vehicle API", description = "Transporto priemonių valdymo endpointai")
@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @Operation(summary = "Registruoti transporto priemonę")
    @PostMapping("/register")
    public ApiResponse registerVehicle(
            @Valid @RequestBody RegisterVehicleRequest request
    ) {
        return vehicleService.registerVehicle(request);
    }

    @Operation(summary = "Transporto priemonės paieška")
    @GetMapping("/{vehicleId}")
    public VehicleResponse getVehicle(
            @PathVariable Long vehicleId
    ) {
        return vehicleService.getVehicle(vehicleId);
    }

    @Operation(summary = "Transporto priemonės")
    @GetMapping
    public Page<VehicleResponse> getVehicles(Pageable pageable) {
        return vehicleService.getVehicles(pageable);
    }

    @Operation(summary = "Savininko keitimas")
    @PostMapping("/{vehicleId}/transfer-owner")
    public ApiResponse transferOwnership(
            @PathVariable Long vehicleId,
            @Valid @RequestBody TransferOwnerRequest request
    ) {
        return vehicleService.transferOwnership(vehicleId, request);
    }

    @Operation(summary = "Pašalinti transporto priemonę")
    @DeleteMapping("/{vehicleId}")
    public ApiResponse deleteVehicle(
            @PathVariable Long vehicleId
    ) {
        return vehicleService.deleteVehicle(vehicleId);
    }
}