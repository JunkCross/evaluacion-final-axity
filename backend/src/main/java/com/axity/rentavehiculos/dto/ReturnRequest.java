package com.axity.rentavehiculos.dto;

import com.axity.rentavehiculos.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos para registrar la devolucion. vehicleStatus indica como queda el carro
 * (DISPONIBLE o MANTENIMIENTO si tiene alguna falla).
 */
public record ReturnRequest(
        LocalDate returnDate,
        @NotNull(message = "Debe indicar el estado del vehiculo") VehicleStatus vehicleStatus,
        @Size(max = 255) String conditionNotes,
        @Size(max = 255) String returnNotes
) {
}
