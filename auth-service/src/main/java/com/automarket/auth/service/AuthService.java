package com.automarket.auth.service;

import com.automarket.auth.entity.Role;
import com.automarket.auth.entity.User;
import com.automarket.auth.repository.UserRepository;
import com.automarket.dto.AuthResponse;
import com.automarket.dto.LoginRequest;
import com.automarket.dto.RegisterRequest;
import com.automarket.exception.EmailAlreadyExistsException;
import com.automarket.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .role(Role.DEALER_AGENT)
                .enabled(true)
                .createdAt(Instant.now())
                .build();

        userRepository.save(user);

        Map<String, Object> claims = Map.of(
                "role", user.getRole().name(),
                "userId", user.getId().toString()
                );
        String accessToken = jwtService.generateAccessToken(claims, user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new AuthResponse(accessToken, refreshToken, user.getEmail(), user.getFirstName(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Map<String, Object> claims = Map.of(
                "role", user.getRole().name(),
                "userId", user.getId().toString()
        );
        String accessToken = jwtService.generateAccessToken(claims, user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new AuthResponse(accessToken, refreshToken, user.getEmail(), user.getFirstName(), user.getRole().name());
    }
}
