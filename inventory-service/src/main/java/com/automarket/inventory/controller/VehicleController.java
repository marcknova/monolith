package com.automarket.inventory.controller;

import com.automarket.dto.PageResponse;
import com.automarket.inventory.dto.CreateVehicleRequest;
import com.automarket.inventory.dto.UpdateDescriptionRequest;
import com.automarket.dto.vehicle.VehicleResponse;
import com.automarket.inventory.dto.VehicleSearchCriteria;
import com.automarket.inventory.service.VehicleService;
import com.automarket.pagination.PageMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
public class VehicleController {
    private final VehicleService service;

    @PostMapping
    //@PreAuthorize("hasAnyRole('DEALER_AGENT', 'DEALER_ADMIN')")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody CreateVehicleRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DEALER_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/description")
    public ResponseEntity<VehicleResponse> updateDescription(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDescriptionRequest request) {
        return ResponseEntity.ok(service.updateDescription(id, request.description()));
    }

    @GetMapping
    public ResponseEntity<PageResponse<VehicleResponse>> getVehicles(
            @ModelAttribute VehicleSearchCriteria criteria,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(
                PageMapper.from(service.search(criteria, pageable))
        );
    }
}
