package com.example.vehicleregistry.service;

import com.example.vehicleregistry.dto.request.RegisterVehicleRequest;
import com.example.vehicleregistry.dto.request.TransferOwnerRequest;
import com.example.vehicleregistry.dto.response.ApiResponse;
import com.example.vehicleregistry.dto.response.VehicleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VehicleService {

    ApiResponse registerVehicle(RegisterVehicleRequest request);

    VehicleResponse getVehicle(Long vehicleId);

    ApiResponse transferOwnership(Long vehicleId, TransferOwnerRequest request);

    ApiResponse deleteVehicle(Long vehicleId);

    Page<VehicleResponse> getVehicles(Pageable pageable);
}