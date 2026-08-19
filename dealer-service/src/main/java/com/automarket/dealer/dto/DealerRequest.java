package com.automarket.dealer.dto;

import com.automarket.dealer.entity.Plan;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DealerRequest(

        @NotBlank
        String name,

        @NotBlank @Email
        String email,

        @NotBlank
        @Pattern(regexp = "^[a-z0-9-]+$", message = "Subdomain may only contain lowercase letters, digits and hyphens")
        String subdomain,

        @NotNull
        Plan plan
) {}
