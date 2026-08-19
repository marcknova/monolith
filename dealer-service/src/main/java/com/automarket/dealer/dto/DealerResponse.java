package com.automarket.dealer.dto;

import com.automarket.dealer.entity.Dealer;
import com.automarket.dealer.entity.Plan;

import java.time.Instant;
import java.util.UUID;

public record DealerResponse(
        UUID id,
        String name,
        String email,
        String subdomain,
        Plan plan,
        Instant createdAt
) {
    public static DealerResponse from(Dealer dealer) {
        return new DealerResponse(
                dealer.getId(),
                dealer.getName(),
                dealer.getEmail(),
                dealer.getSubdomain(),
                dealer.getPlan(),
                dealer.getCreatedAt()
        );
    }
}
