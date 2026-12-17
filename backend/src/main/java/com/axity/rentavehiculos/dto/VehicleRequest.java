package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record VehicleRequest(
        @NotBlank(message = "La placa es obligatoria")
        @Size(max = 15)
        String plate,

        @NotBlank(message = "La marca es obligatoria")
        String brand,

        @NotBlank(message = "El modelo es obligatorio")
        String model,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 2000, message = "El año minimo es 2000")
        @Max(value = 2030, message = "El año no es valido")
        Integer year,

        String color,

        @NotNull(message = "El numero de asientos es obligatorio")
        @Min(2) @Max(15)
        Integer seats,

        @NotBlank(message = "La transmision es obligatoria")
        String transmission,

        // si viene vacia se usa la tarifa de la categoria
        @DecimalMin(value = "1.0", message = "La tarifa debe ser mayor a 0")
        BigDecimal dailyRate,

        @NotNull(message = "La categoria es obligatoria")
        Long categoryId,

        String conditionNotes
) {
}
