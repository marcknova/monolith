package com.automarket.inventory.ai;

import java.util.UUID;

public record GenerateDescriptionRequest(
        UUID vehicleId
) {
}