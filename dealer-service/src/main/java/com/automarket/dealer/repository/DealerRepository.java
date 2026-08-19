package com.automarket.dealer.repository;

import com.automarket.dealer.entity.Dealer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DealerRepository extends JpaRepository<Dealer, UUID> {

    Optional<Dealer> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsBySubdomain(String subdomain);

    boolean existsBySubdomainAndIdNot(String subdomain, UUID id);

    boolean existsByEmailAndIdNot(String email, UUID id);
}