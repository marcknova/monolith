package com.automarket.monolith.vehicle.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateDescriptionRequest(
        @NotBlank(message = "La descripción no puede estar vacía")
        @Size(max = 2000, message = "La descripción no puede exceder los 150 caracteres")
        String description
) {
}
