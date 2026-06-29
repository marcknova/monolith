package com.automarket.monolith.ai.dto;

import java.util.UUID;

public record GenerateDescriptionRequest(
        UUID vehicleId
) {
}