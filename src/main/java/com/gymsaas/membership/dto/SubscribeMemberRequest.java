package com.gymsaas.membership.dto;

import com.gymsaas.payment.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class SubscribeMemberRequest {

    @NotNull(message = "Member ID is required")
    private UUID memberId;

    @NotNull(message = "Plan ID is required")
    private UUID planId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @DecimalMin(value = "0.0", message = "Discount must be non-negative")
    private BigDecimal discountPct = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Discount amount must be non-negative")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private String transactionId;
    private String notes;
}
