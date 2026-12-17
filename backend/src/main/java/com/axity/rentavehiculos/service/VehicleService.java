package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.VehicleRequest;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.dto.VehicleStatusRequest;

import java.util.List;

public interface VehicleService {

    List<VehicleResponse> findAll();

    List<VehicleResponse> findAvailable();

    VehicleResponse findById(Long id);

    VehicleResponse create(VehicleRequest request);

    VehicleResponse update(Long id, VehicleRequest request);

    VehicleResponse changeStatus(Long id, VehicleStatusRequest request);

    void delete(Long id);
}
