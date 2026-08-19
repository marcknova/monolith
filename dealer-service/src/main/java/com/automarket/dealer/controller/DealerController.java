package com.automarket.dealer.controller;

import com.automarket.dealer.dto.DealerRequest;
import com.automarket.dealer.dto.DealerResponse;
import com.automarket.dealer.service.DealerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dealers")
@RequiredArgsConstructor
public class DealerController {

    private final DealerService dealerService;

    @PostMapping
    public ResponseEntity<DealerResponse> create(@Valid @RequestBody DealerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dealerService.createDealer(request));
    }

    @GetMapping
    public ResponseEntity<List<DealerResponse>> getAll() {
        return ResponseEntity.ok(dealerService.getAllDealers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DealerResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(dealerService.getDealerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DealerResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody DealerRequest request) {
        return ResponseEntity.ok(dealerService.updateDealer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        dealerService.deleteDealer(id);
        return ResponseEntity.noContent().build();
    }
}
