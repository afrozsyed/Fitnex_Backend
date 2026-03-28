package com.gymsaas.payment.dto;

import com.gymsaas.payment.enums.PaymentMethod;
import com.gymsaas.payment.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class PaymentResponse {
    private UUID id;
    private UUID gymId;
    private UUID memberId;
    private String memberName;
    private UUID subscriptionId;
    private BigDecimal amount;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal netAmount;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private String transactionId;
    private String referenceNumber;
    private Instant paymentDate;
    private String notes;
    private Instant createdAt;
}
