package com.automarket.lead.dto;

import com.automarket.lead.entity.Lead;
import com.automarket.lead.entity.LeadStatus;

import java.time.Instant;
import java.util.UUID;

public record LeadResponse(
        UUID id,
        UUID vehicleId,
        UUID dealerId,
        String firstName,
        String lastName,
        String email,
        String phone,
        String message,
        LeadStatus status,
        Instant createdAt
) {
    public static LeadResponse from(Lead lead) {
        return new LeadResponse(
                lead.getId(),
                lead.getVehicleId(),
                lead.getDealerId(),
                lead.getFirstName(),
                lead.getLastName(),
                lead.getEmail(),
                lead.getPhone(),
                lead.getMessage(),
                lead.getStatus(),
                lead.getCreatedAt()
        );
    }
}
