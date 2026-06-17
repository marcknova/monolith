package com.automarket.monolith.user.auth;

import com.automarket.monolith.security.JwtService;
import com.automarket.monolith.shared.error.EmailAlreadyExistsException;
import com.automarket.monolith.user.User;
import com.automarket.monolith.user.UserRepository;
import com.automarket.monolith.user.Role;
import com.automarket.monolith.user.auth.dto.AuthResponse;
import com.automarket.monolith.user.auth.dto.LoginRequest;
import com.automarket.monolith.user.auth.dto.RegisterRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 1. Verificar si el email ya existe
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        // 2. Crear nuevo usuario (el password se hashea automáticamente)
        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password())) // ← Nunca texto plano
                .firstName(request.firstName())
                .lastName(request.lastName())
                .role(Role.DEALER_AGENT) // Rol por defecto
                .enabled(true)
                .createdAt(Instant.now())
                .build();

        // 3. Guardar en base de datos
        User savedUser = userRepository.save(user);

        // 4. Generar tokens (necesitamos un UserDetails)
        UserDetails userDetails = buildUserDetails(savedUser);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // 5. Devolver respuesta
        return new AuthResponse(
                accessToken,
                refreshToken,
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {
        try {
            // 1. Autenticar usando AuthenticationManager
            // Spring Security valida las credenciales automáticamente
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email(),
                            request.password()
                    )
            );

            // 2. Si llegamos aquí, las credenciales son correctas
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // 3. Buscar el usuario completo (para obtener firstName, role, etc.)
            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // 4. Generar tokens
            String accessToken = jwtService.generateAccessToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            // 5. Devolver respuesta
            return new AuthResponse(
                    accessToken,
                    refreshToken,
                    user.getEmail(),
                    user.getFirstName(),
                    user.getRole().name()
            );

        } catch (BadCredentialsException e) {
            // Spring lanza esta excepción cuando las credenciales son incorrectas
            throw new BadCredentialsException("Email o contraseña incorrectos");
        }
    }

    // Método auxiliar para construir UserDetails desde User
    private UserDetails buildUserDetails(User user) {
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }
}