package com.axity.rentavehiculos.dto;

import java.math.BigDecimal;

public record VehicleResponse(
        Long id,
        String plate,
        String brand,
        String model,
        Integer year,
        String color,
        Integer seats,
        String transmission,
        BigDecimal dailyRate,
        String status,
        String conditionNotes,
        Long categoryId,
        String categoryName
) {
}
