package com.automarket.monolith.user.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequest (
    @NotBlank(message = "Email is required")
    String email,

    @NotBlank(message = "Email is required")
    String password,

    @NotBlank(message = "Email is required")
    String firstName,

    @NotBlank(message = "Email is required")
    String lastName
){}