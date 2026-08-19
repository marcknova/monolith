package com.automarket.lead.client;

import com.automarket.dto.vehicle.VehicleResponse;
import com.automarket.lead.exception.InventoryServiceUnavailableException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class InventoryServiceFallbackFactory
        implements FallbackFactory<InventoryServiceClient> {

    @Override
    public InventoryServiceClient create(Throwable cause) {

        return new InventoryServiceClient() {

            @Override
            public VehicleResponse getVehicleById(UUID id) {

                throw new InventoryServiceUnavailableException(
                        "Inventory Service is currently unavailable.",
                        cause
                );
            }

        };
    }
}