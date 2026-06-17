package com.automarket.monolith.vehicle.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateVehicleRequest(
        @NotBlank String make,
        @NotBlank String model,
        @NotNull @Min(1900) @Max(2030) Integer year,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        String description
) {}
