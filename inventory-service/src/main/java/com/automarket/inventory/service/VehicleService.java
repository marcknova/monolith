package com.automarket.inventory.service;

import com.automarket.inventory.dto.CreateVehicleRequest;
import com.automarket.inventory.dto.VehicleResponse;
import com.automarket.inventory.dto.VehicleSearchCriteria;
import com.automarket.inventory.entity.Vehicle;
import com.automarket.inventory.exception.VehicleNotFoundException;
import com.automarket.inventory.repository.VehicleRepository;
import com.automarket.inventory.specification.VehicleSpecs;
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

        return toResponse(repository.save(vehicle));
    }

    public List<VehicleResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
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
        return toResponse(repository.save(vehicle));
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
            spec = spec.and(VehicleSpecs.yearEquals(criteria.year()));
        }
        if (criteria.status() != null) {
            spec = spec.and(VehicleSpecs.hasStatus(criteria.status()));
        }

        return repository.findAll(spec, pageable).map(this::toResponse);
    }

    private VehicleResponse toResponse(Vehicle v) {
        return new VehicleResponse(
                v.getId(), v.getMake(), v.getModel(),
                v.getYear(), v.getPrice(), v.getDescription(),
                v.getStatus(), v.getCreatedAt()
        );
    }
}
