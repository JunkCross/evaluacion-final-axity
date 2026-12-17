package com.axity.rentavehiculos.dto;

import com.axity.rentavehiculos.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;

public record VehicleStatusRequest(
        @NotNull(message = "El estado es obligatorio") VehicleStatus status,
        String conditionNotes
) {
}
