package com.gymsaas.membership.dto;

import com.gymsaas.membership.enums.BillingCycle;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
public class MembershipPlanResponse {
    private UUID id;
    private UUID gymId;
    private String name;
    private String description;
    private Integer durationDays;
    private BigDecimal price;
    private BillingCycle billingCycle;
    private Integer maxFreezes;
    private Map<String, Object> features;
    private Boolean isActive;
    private Integer sortOrder;
    private Instant createdAt;
}
