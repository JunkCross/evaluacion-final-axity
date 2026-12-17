package com.axity.rentavehiculos.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calcula los dias y el costo de una renta.
 * Si se entrega el mismo dia se cobra 1 dia minimo.
 */
@Component
public class RentalCostCalculator {

    public long calculateDays(LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end);
        return Math.max(days, 1);
    }

    public BigDecimal calculateTotal(LocalDate start, LocalDate end, BigDecimal dailyRate) {
        long days = calculateDays(start, end);
        return dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }
}
