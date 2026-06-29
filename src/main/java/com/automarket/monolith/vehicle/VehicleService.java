/*
package com.automarket.monolith.vehicle;

import com.automarket.monolith.shared.error.VehicleNotFoundException;
import com.automarket.monolith.vehicle.dto.CreateVehicleRequest;
import com.automarket.monolith.vehicle.dto.VehicleResponse;
import com.automarket.monolith.vehicle.dto.VehicleSearchCriteria;
import com.automarket.monolith.vehicle.specification.VehicleSpecs;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.awt.print.Pageable;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository repository;

    public VehicleResponse create(CreateVehicleRequest request) {
        Vehicle vehicle = new Vehicle();
        vehicle.setMake(request.make());
        vehicle.setModel(request.model());
        vehicle.setYear(request.year());
        vehicle.setPrice(request.price());
        vehicle.setDescription(request.description());

        Vehicle saved = repository.save(vehicle);
        return toResponse(saved);
    }

    public List<VehicleResponse> findAll(){
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private VehicleResponse toResponse(Vehicle v) {
        return new VehicleResponse(
                v.getId(), v.getMake(), v.getModel(),
                v.getYear(), v.getPrice(), v.getDescription(),
                v.getStatus(), v.getCreatedAt()
        );
    }

    public VehicleResponse findById(UUID id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new VehicleNotFoundException(id));
    }

    public Vehicle findVehicleById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(id));
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new VehicleNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public VehicleResponse updateDescription(UUID id, String description) {
        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(id));
        vehicle.setDescription(description);
        Vehicle saved = repository.save(vehicle);
        return toResponse(saved);
    }

    public Page<VehicleResponse> search(VehicleSearchCriteria criteria, Pageable pageable) {
        Specification<Vehicle> spec = Specification.where(null);

        if (criteria.make() != null && !criteria.make().isEmpty()) {
            spec = spec.and(VehicleSpecs.hasMake(criteria.make()));
        }

        if (criteria.minPrice() != null) {
            spec = spec.and(VehicleSpecs.priceGreaterThanOrEqual(criteria.minPrice()));
        }

        if (criteria.maxPrice() != null) {
            spec = spec.and(VehicleSpecs.priceLessThanOrEqual(criteria.maxPrice()));
        }

        if (criteria.year() != null) {
            spec = spec.and(VehicleSpecs.yearEquals(criteria.year()));
        }

        if (criteria.status() != null) {
            spec = spec.and(VehicleSpecs.hasStatus(criteria.status()));
        }

        Page<Vehicle> vehiclePage = repository.findAll(spec, pageable);

        return vehiclePage.map(this::toResponse);
    }
}
*/

package com.automarket.monolith.vehicle;

import com.automarket.monolith.shared.error.VehicleNotFoundException;
import com.automarket.monolith.vehicle.dto.CreateVehicleRequest;
import com.automarket.monolith.vehicle.dto.VehicleResponse;
import com.automarket.monolith.vehicle.dto.VehicleSearchCriteria;
import com.automarket.monolith.vehicle.specification.VehicleSpecs;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository repository;

    public VehicleResponse create(CreateVehicleRequest request) {
        Vehicle vehicle = new Vehicle();
        vehicle.setMake(request.make());
        vehicle.setModel(request.model());
        vehicle.setYear(request.year());
        vehicle.setPrice(request.price());
        vehicle.setDescription(request.description());

        Vehicle saved = repository.save(vehicle);
        return toResponse(saved);
    }

    public List<VehicleResponse> findAll(){
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private VehicleResponse toResponse(Vehicle v) {
        return new VehicleResponse(
                v.getId(), v.getMake(), v.getModel(),
                v.getYear(), v.getPrice(), v.getDescription(),
                v.getStatus(), v.getCreatedAt()
        );
    }

    public VehicleResponse findById(UUID id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new VehicleNotFoundException(id));
    }

    public Vehicle findVehicleById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(id));
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new VehicleNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public VehicleResponse updateDescription(UUID id, String description) {
        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(id));
        vehicle.setDescription(description);
        Vehicle saved = repository.save(vehicle);
        return toResponse(saved);
    }

    public Page<VehicleResponse> search(VehicleSearchCriteria criteria, Pageable pageable) {
        Specification<Vehicle> spec = Specification.allOf();

        if (criteria.make() != null && !criteria.make().isEmpty()) {
            spec = spec.and(VehicleSpecs.hasMake(criteria.make()));
        }

        if (criteria.minPrice() != null) {
            spec = spec.and(VehicleSpecs.priceGreaterThanOrEqual(criteria.minPrice()));
        }

        if (criteria.maxPrice() != null) {
            spec = spec.and(VehicleSpecs.priceLessThanOrEqual(criteria.maxPrice()));
        }

        if (criteria.year() != null) {
            spec = spec.and(VehicleSpecs.yearEquals(criteria.year()));  // ← CORREGIDO
        }

        if (criteria.status() != null) {
            spec = spec.and(VehicleSpecs.hasStatus(criteria.status()));
        }

        Page<Vehicle> vehiclePage = repository.findAll(spec, pageable);

        return vehiclePage.map(this::toResponse);
    }
}