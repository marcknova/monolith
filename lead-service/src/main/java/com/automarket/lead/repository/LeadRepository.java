package com.automarket.lead.repository;

import com.automarket.lead.entity.Lead;
import com.automarket.lead.entity.LeadStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeadRepository extends JpaRepository<Lead, UUID> {

    List<Lead> findByDealerId(UUID dealerId);

    List<Lead> findByVehicleId(UUID vehicleId);

    List<Lead> findByStatus(LeadStatus status);

    List<Lead> findByDealerIdAndStatus(UUID dealerId, LeadStatus status);

    boolean existsByEmailAndVehicleId(String email, UUID vehicleId);
}
