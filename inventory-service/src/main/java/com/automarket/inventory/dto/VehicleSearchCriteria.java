package com.automarket.inventory.dto;

import com.automarket.inventory.entity.VehicleStatus;

import java.math.BigDecimal;

public record VehicleSearchCriteria(
        String make,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer year,
        VehicleStatus status
) {
}
