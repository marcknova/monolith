package com.automarket.lead.dto;

import com.automarket.lead.entity.LeadStatus;
import jakarta.validation.constraints.NotNull;

public record LeadStatusRequest(@NotNull LeadStatus status) {}
