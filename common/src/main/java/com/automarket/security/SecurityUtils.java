package com.automarket.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;
import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    private static Optional<HttpServletRequest> getCurrentRequest() {

        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();

        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return Optional.empty();
        }

        return Optional.of(servletAttributes.getRequest());
    }

    public static UUID getCurrentUserId() {

        return getCurrentRequest()
                .map(request -> request.getHeader(SecurityConstants.USER_ID_HEADER))
                .filter(header -> !header.isBlank())
                .map(UUID::fromString)
                .orElse(null);
    }

    public static String getCurrentUserRole() {

        return getCurrentRequest()
                .map(request -> request.getHeader(SecurityConstants.USER_ROLE_HEADER))
                .filter(header -> !header.isBlank())
                .orElse(null);
    }

    public static boolean isAuthenticated() {
        return getCurrentUserId() != null;
    }
}