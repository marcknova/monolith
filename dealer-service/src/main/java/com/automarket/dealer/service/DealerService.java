package com.automarket.dealer.service;

import com.automarket.dealer.dto.DealerRequest;
import com.automarket.dealer.dto.DealerResponse;
import com.automarket.dealer.entity.Dealer;
import com.automarket.dealer.repository.DealerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DealerService {

    private final DealerRepository dealerRepository;

    @Transactional
    public DealerResponse createDealer(DealerRequest request) {
        if (dealerRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already in use: " + request.email());
        }
        if (dealerRepository.existsBySubdomain(request.subdomain())) {
            throw new IllegalArgumentException("Subdomain already taken: " + request.subdomain());
        }

        Dealer dealer = Dealer.builder()
                .name(request.name())
                .email(request.email())
                .subdomain(request.subdomain())
                .plan(request.plan())
                .build();

        return DealerResponse.from(dealerRepository.save(dealer));
    }

    public DealerResponse getDealerById(UUID id) {
        return dealerRepository.findById(id)
                .map(DealerResponse::from)
                .orElseThrow(() -> new NoSuchElementException("Dealer not found: " + id));
    }

    public List<DealerResponse> getAllDealers() {
        return dealerRepository.findAll().stream()
                .map(DealerResponse::from)
                .toList();
    }

    @Transactional
    public DealerResponse updateDealer(UUID id, DealerRequest request) {
        Dealer dealer = dealerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dealer not found: " + id));

        if (!dealer.getEmail().equals(request.email())
                && dealerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new IllegalArgumentException("Email already in use: " + request.email());
        }
        if (!dealer.getSubdomain().equals(request.subdomain())
                && dealerRepository.existsBySubdomainAndIdNot(request.subdomain(), id)) {
            throw new IllegalArgumentException("Subdomain already taken: " + request.subdomain());
        }

        dealer.setName(request.name());
        dealer.setEmail(request.email());
        dealer.setSubdomain(request.subdomain());
        dealer.setPlan(request.plan());

        return DealerResponse.from(dealerRepository.save(dealer));
    }

    @Transactional
    public void deleteDealer(UUID id) {
        if (!dealerRepository.existsById(id)) {
            throw new NoSuchElementException("Dealer not found: " + id);
        }
        dealerRepository.deleteById(id);
    }
}
