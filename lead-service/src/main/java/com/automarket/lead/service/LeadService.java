package com.automarket.lead.service;

import com.automarket.lead.integration.InventoryIntegrationService;
import com.automarket.lead.dto.LeadRequest;
import com.automarket.lead.dto.LeadResponse;
import com.automarket.lead.entity.Lead;
import com.automarket.lead.entity.LeadStatus;
import com.automarket.lead.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeadService {

    private final LeadRepository leadRepository;
    private final InventoryIntegrationService inventoryIntegrationService; //before inventoryClient

    @Transactional
    public LeadResponse createLead(LeadRequest request) {
        if (leadRepository.existsByEmailAndVehicleId(request.email(), request.vehicleId())) {
            throw new IllegalArgumentException(
                    "A lead for this email and vehicle already exists");
        }

        inventoryIntegrationService.getVehicleById(request.vehicleId()); //before inventoryClient

        Lead lead = Lead.builder()
                .vehicleId(request.vehicleId())
                .dealerId(request.dealerId())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .message(request.message())
                .build();

        return LeadResponse.from(leadRepository.save(lead));
    }

    public LeadResponse getLeadById(UUID id) {
        return leadRepository.findById(id)
                .map(LeadResponse::from)
                .orElseThrow(() -> new NoSuchElementException("Lead not found: " + id));
    }

    public List<LeadResponse> getAllLeads() {
        return leadRepository.findAll().stream()
                .map(LeadResponse::from)
                .toList();
    }

    @Transactional
    public LeadResponse updateLeadStatus(UUID id, LeadStatus newStatus) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Lead not found: " + id));

        lead.setStatus(newStatus);
        return LeadResponse.from(leadRepository.save(lead));
    }

    @Transactional
    public void deleteLead(UUID id) {
        if (!leadRepository.existsById(id)) {
            throw new NoSuchElementException("Lead not found: " + id);
        }
        leadRepository.deleteById(id);
    }
}
