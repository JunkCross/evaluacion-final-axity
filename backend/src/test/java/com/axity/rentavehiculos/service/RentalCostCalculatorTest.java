package com.axity.rentavehiculos.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RentalCostCalculatorTest {

    private final RentalCostCalculator calculator = new RentalCostCalculator();

    @Test
    void calculaDiasEntreFechas() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        assertEquals(4, calculator.calculateDays(start, LocalDate.of(2026, 12, 5)));
    }

    @Test
    void mismoDiaCobraUnDia() {
        LocalDate today = LocalDate.of(2026, 12, 1);
        assertEquals(1, calculator.calculateDays(today, today));
    }

    @Test
    void calculaTotal() {
        BigDecimal total = calculator.calculateTotal(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4),
                new BigDecimal("550.00"));
        assertEquals(new BigDecimal("1650.00"), total);
    }
}
