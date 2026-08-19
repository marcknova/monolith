package com.automarket.lead.client;

import com.automarket.dto.vehicle.VehicleResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(
        name = "inventory-service",
        url = "${inventory.service.url}",
        fallbackFactory = InventoryServiceFallbackFactory.class
)
public interface InventoryServiceClient {

    @GetMapping("/api/v1/vehicles/{id}")
    VehicleResponse getVehicleById(@PathVariable UUID id);
}
