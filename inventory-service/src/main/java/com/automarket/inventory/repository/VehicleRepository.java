package com.automarket.inventory.repository;

import com.automarket.inventory.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface VehicleRepository extends
        JpaRepository<Vehicle, UUID>,
        JpaSpecificationExecutor<Vehicle> {
}
