package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RentalRequest(
        @NotNull(message = "El cliente es obligatorio") Long customerId,
        @NotNull(message = "El vehiculo es obligatorio") Long vehicleId,
        @NotNull(message = "La fecha de inicio es obligatoria") LocalDate startDate,
        @NotNull(message = "La fecha de fin es obligatoria") LocalDate endDate,
        @Size(max = 255) String startNotes
) {
}
