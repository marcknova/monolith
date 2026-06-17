package com.automarket.monolith.vehicle.dto;

import com.automarket.monolith.vehicle.VehicleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record VehicleResponse(
        UUID id,
        String make,
        String model,
        Integer year,
        BigDecimal price,
        String description,
        VehicleStatus status,
        Instant createdAt
) {}
