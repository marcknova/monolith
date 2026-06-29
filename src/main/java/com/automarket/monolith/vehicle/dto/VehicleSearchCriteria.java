package com.automarket.monolith.vehicle.dto;

import com.automarket.monolith.vehicle.VehicleStatus;

import java.math.BigDecimal;

public record VehicleSearchCriteria(
        String make,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer year,
        VehicleStatus status
) {
}
