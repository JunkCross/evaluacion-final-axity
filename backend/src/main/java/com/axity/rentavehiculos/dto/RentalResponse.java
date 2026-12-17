package com.axity.rentavehiculos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RentalResponse(
        Long id,
        Long customerId,
        String customerName,
        Long vehicleId,
        String vehicleDescription,
        String plate,
        String employeeName,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate returnDate,
        BigDecimal dailyRate,
        BigDecimal estimatedTotal,
        BigDecimal finalTotal,
        String status,
        String startNotes,
        String returnNotes
) {
}
