package com.axity.rentavehiculos.dto;

import java.time.LocalDate;

public record CustomerResponse(
        Long id,
        String fullName,
        String address,
        LocalDate birthDate,
        String phone,
        int age
) {
}
