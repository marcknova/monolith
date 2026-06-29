package com.automarket.monolith.ai;

import com.automarket.monolith.user.User;
import com.automarket.monolith.vehicle.Vehicle;
import com.automarket.monolith.vehicle.VehicleService;
import jakarta.annotation.PostConstruct;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1/ai/vehicles")
public class AiController {
    private final AiService descriptionService;
    private final VehicleService vehicleService;

    private final Map<UUID, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS_PER_HOUR = 10;
    private static final long WINDOW_MILLIS = 3600_000;

    private static final Logger logger = LoggerFactory.getLogger(AiController.class);

    @PostConstruct
    public void init() {
        logger.info("✅ AiController ha sido cargado correctamente");
    }

    public AiController(AiService descriptionService, VehicleService vehicleService) {
        this.descriptionService = descriptionService;
        this.vehicleService = vehicleService;
        logger.info("🔧 AiController inicializado con AiService: {} y VehicleService: {}",
                descriptionService != null ? "✅" : "❌",
                vehicleService != null ? "✅" : "❌");
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no autenticado");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return ((User) principal).getId();
        }

        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No se pudo identificar al usuario");
    }

    private void checkRateLimit(UUID userId) {
        RateLimitInfo info = rateLimitMap.computeIfAbsent(userId,
                k -> new RateLimitInfo(0, Instant.now()));

        if (Instant.now().isAfter(info.windowStart.plusMillis(WINDOW_MILLIS))) {
            info.count.set(0);
            info.windowStart = Instant.now();
        }

        if (info.count.get() >= MAX_REQUESTS_PER_HOUR) {
            long resetInSeconds = WINDOW_MILLIS / 1000 -
                    (Instant.now().getEpochSecond() - info.windowStart.getEpochSecond());
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    String.format("Límite de %d generaciones por hora excedido. Podrás generar nuevamente en %d segundos.",
                            MAX_REQUESTS_PER_HOUR, resetInSeconds)
            );
        }

        info.count.incrementAndGet();
    }

    /**
     * Version normal asíncrona
     * POST /api/v1/ai/vehicles/{vehicleId}/describe
     */
    @PostMapping("/{vehicleId}/describe")
    public ResponseEntity<Map<String, String>> describe(@PathVariable UUID vehicleId) {
        logger.info("📝 POST /{}/describe - vehicleId: {}", vehicleId);
        UUID userId = getCurrentUserId();
        logger.info("👤 Usuario autenticado: {}", userId);
        checkRateLimit(userId);

        Vehicle vehicle = vehicleService.findVehicleById(vehicleId);
        String description = descriptionService.generateDescription(vehicle);

        return ResponseEntity.ok(Map.of("description", description));
    }

    /**
     * Versión streaming (SSE)
     * GET /api/v1/ai/vehicles/{vehicleId}/describe/stream
     */
    @GetMapping(value = "/{vehicleId}/describe/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> describeStream(@PathVariable UUID vehicleId) {
        UUID userId = getCurrentUserId();
        checkRateLimit(userId);

        Vehicle vehicle = vehicleService.findVehicleById(vehicleId);
        return descriptionService.streamDescription(vehicle);
    }

    private static class RateLimitInfo {
        private final AtomicInteger count;
        private Instant windowStart;

        public RateLimitInfo(int initialCount, Instant windowStart) {
            this.count = new AtomicInteger(initialCount);
            this.windowStart = windowStart;
        }
    }

}