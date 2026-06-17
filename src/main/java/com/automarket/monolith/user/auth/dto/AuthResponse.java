package com.automarket.monolith.user.auth.dto;

public record AuthResponse (
    String accessToken,
    String refreshToken,

    String email,
    String firstName,
    String role
){

public AuthResponse(String accessToken, String email, String firstName, String role) {
    this(accessToken, null, email, firstName, role);
}
}


