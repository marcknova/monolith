package com.automarket.monolith.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Extraer el header Authorization
        final String authHeader = request.getHeader("Authorization");

        // 2. Verificar que exista y empiece con "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Continúa sin autenticar
            return;
        }

        // 3. Extraer el token (eliminar "Bearer ")
        final String jwt = authHeader.substring(7);

        try {
            // 4. Extraer el email del token
            final String userEmail = jwtService.extractEmail(jwt);

            // 5. Validar que no esté ya autenticado (optimización)
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Cargar el usuario desde la base de datos
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

                // 7. Validar el token
                if (jwtService.isTokenValid(jwt, userDetails)) {

                    // 8. Crear el token de autenticación
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,           // Principal (el usuario)
                                    null,                  // Credenciales (null por seguridad)
                                    userDetails.getAuthorities()  // Roles/permisos
                            );

                    // 9. Agregar detalles del request (IP, sesión, etc.)
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // 10. ¡LO MÁS IMPORTANTE! Setear la autenticación en el contexto
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    // Opcional: Log para debugging
                    logger.debug("Usuario autenticado: " + userEmail);
                }
            }
        } catch (Exception e) {
            // Opcional: Log del error
            logger.error("Error procesando token JWT: " + e.getMessage());
            // No lanzamos excepción aquí, dejamos que el filterChain continúe
            // pero el SecurityContextHolder quedará vacío (no autenticado)
        }

        // 11. Continuar con el siguiente filtro o el controller
        filterChain.doFilter(request, response);
    }
}