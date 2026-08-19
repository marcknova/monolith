package com.automarket.lead.integration;

import com.automarket.dto.vehicle.VehicleResponse;
import com.automarket.lead.exception.VehicleNotFoundException;
import com.automarket.lead.client.InventoryServiceClient;
import com.automarket.lead.exception.InventoryServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import feign.FeignException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryIntegrationService {
    private final InventoryServiceClient inventoryClient;

    @CircuitBreaker( name = "inventoryService", fallbackMethod = "getVehicleFallback" )

    public VehicleResponse getVehicleById(UUID vehicleId) {
        try {
            return inventoryClient.getVehicleById(vehicleId);
        } catch (FeignException.NotFound ex) {
            throw new VehicleNotFoundException(vehicleId);
        }
    }
    private VehicleResponse getVehicleFallback( UUID vehicleId, VehicleNotFoundException exception ) {
        throw exception;
    }

    private VehicleResponse getVehicleFallback( UUID vehicleId, Throwable throwable ) {
        throw new InventoryServiceUnavailableException( "Inventory Service is currently unavailable", throwable );
    }
}