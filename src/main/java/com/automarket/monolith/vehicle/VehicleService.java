package com.automarket.monolith.vehicle;

import com.automarket.monolith.shared.error.VehicleNotFoundException;
import com.automarket.monolith.vehicle.dto.CreateVehicleRequest;
import com.automarket.monolith.vehicle.dto.VehicleResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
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

    @Transactional
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new VehicleNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
