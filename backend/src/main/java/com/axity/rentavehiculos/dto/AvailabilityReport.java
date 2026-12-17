package com.axity.rentavehiculos.dto;

import java.util.List;

public record AvailabilityReport(
        long total,
        long available,
        long rented,
        long maintenance,
        List<VehicleResponse> availableVehicles
) {
}
