package com.automarket.monolith.vehicle;

import com.automarket.monolith.vehicle.dto.CreateVehicleRequest;
import com.automarket.monolith.vehicle.dto.UpdateDescriptionRequest;
import com.automarket.monolith.vehicle.dto.VehicleResponse;
import com.automarket.monolith.vehicle.dto.VehicleSearchCriteria;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

    //@GetMapping
    //public List<VehicleResponse> findAll() {
    //    return service.findAll();
    //}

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

    @PatchMapping("/{id}/description")
    public ResponseEntity<VehicleResponse> updateDescription(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDescriptionRequest request) {
        VehicleResponse updatedVehicle = service.updateDescription(id, request.description());
        return ResponseEntity.ok(updatedVehicle);
    }

    @GetMapping
    public Page<VehicleResponse> getVehicles(
            @ModelAttribute VehicleSearchCriteria criteria,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.search(criteria, pageable);
    }
}
