package com.axity.rentavehiculos.dto;

import java.math.BigDecimal;

public record CategoryResponse(Long id, String name, String description, BigDecimal dailyRate) {
}
