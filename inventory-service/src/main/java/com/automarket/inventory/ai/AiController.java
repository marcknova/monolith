package com.automarket.inventory.ai;

import com.automarket.ai.AiService;
import com.automarket.user.User;
import com.automarket.vehicle.Vehicle;
import com.automarket.vehicle.VehicleService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/v1/ai/vehicles")
public class AiController {

    private static final Logger logger = LoggerFactory.getLogger(AiController.class);
    private static final int MAX_REQUESTS_PER_HOUR = 10;
    private static final long WINDOW_MILLIS = 3_600_000;

    private final AiService descriptionService;
    private final VehicleService vehicleService;
    private final Map<UUID, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();

    public AiController(AiService descriptionService, VehicleService vehicleService) {
        this.descriptionService = descriptionService;
        this.vehicleService = vehicleService;
    }

    @PostConstruct
    public void init() {
        logger.info("AiController initialized");
    }

    @PostMapping("/{vehicleId}/describe")
    public ResponseEntity<Map<String, String>> describe(@PathVariable UUID vehicleId) {
        UUID userId = getCurrentUserId();
        checkRateLimit(userId);
        Vehicle vehicle = vehicleService.findVehicleById(vehicleId);
        return ResponseEntity.ok(Map.of("description", descriptionService.generateDescription(vehicle)));
    }

    @GetMapping(value = "/{vehicleId}/describe/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> describeStream(@PathVariable UUID vehicleId) {
        UUID userId = getCurrentUserId();
        checkRateLimit(userId);
        Vehicle vehicle = vehicleService.findVehicleById(vehicleId);
        return descriptionService.streamDescription(vehicle);
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no autenticado");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user.getId();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No se pudo identificar al usuario");
    }

    private void checkRateLimit(UUID userId) {
        RateLimitInfo info = rateLimitMap.computeIfAbsent(userId, k -> new RateLimitInfo(0, Instant.now()));

        if (Instant.now().isAfter(info.windowStart.plusMillis(WINDOW_MILLIS))) {
            info.count.set(0);
            info.windowStart = Instant.now();
        }

        if (info.count.get() >= MAX_REQUESTS_PER_HOUR) {
            long resetInSeconds = WINDOW_MILLIS / 1000 -
                    (Instant.now().getEpochSecond() - info.windowStart.getEpochSecond());
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    String.format("Límite de %d generaciones por hora excedido. Reintentar en %d segundos.",
                            MAX_REQUESTS_PER_HOUR, resetInSeconds)
            );
        }
        info.count.incrementAndGet();
    }

    private static class RateLimitInfo {
        final AtomicInteger count;
        Instant windowStart;

        RateLimitInfo(int initialCount, Instant windowStart) {
            this.count = new AtomicInteger(initialCount);
            this.windowStart = windowStart;
        }
    }
}
