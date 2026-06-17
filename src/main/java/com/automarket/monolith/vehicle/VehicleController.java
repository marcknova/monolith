package com.automarket.monolith.vehicle;

import com.automarket.monolith.vehicle.dto.CreateVehicleRequest;
import com.automarket.monolith.vehicle.dto.VehicleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
public class VehicleController {
    private final VehicleService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody CreateVehicleRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping
    public List<VehicleResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> findById(@PathVariable UUID id) {
        VehicleResponse item = service.findById(id);
        return ResponseEntity.ok(item);
    }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
      service.deleteById(id);
      return ResponseEntity.noContent().build();
  }
}
