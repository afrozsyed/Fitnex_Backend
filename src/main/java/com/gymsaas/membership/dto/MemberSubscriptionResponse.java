package com.gymsaas.membership.dto;

import com.gymsaas.membership.enums.MembershipStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class MemberSubscriptionResponse {
    private UUID id;
    private UUID gymId;
    private UUID memberId;
    private String memberName;
    private UUID planId;
    private String planName;
    private MembershipStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer daysRemaining;
    private BigDecimal netAmount;
    private Integer freezeCount;
    private String notes;
    private Instant createdAt;
}
