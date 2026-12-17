package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El numero de empleado es obligatorio") String employeeNumber,
        @NotBlank(message = "La contraseña es obligatoria") String password
) {
}
