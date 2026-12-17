package com.axity.rentavehiculos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RentalReport(
        LocalDate from,
        LocalDate to,
        int count,
        BigDecimal totalAmount,
        List<RentalResponse> rentals
) {
}
