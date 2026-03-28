package com.gymsaas.payment.service;

import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.exception.ResourceNotFoundException;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.payment.dto.PaymentResponse;
import com.gymsaas.payment.entity.Payment;
import com.gymsaas.payment.enums.PaymentStatus;
import com.gymsaas.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentResponse getPaymentById(UUID paymentId) {
        UUID gymId = currentGymId();
        Payment payment = paymentRepository.findByGymIdAndId(gymId, paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        return toResponse(payment);
    }

    public PagedResponse<PaymentResponse> getPaymentsByGym(Pageable pageable) {
        return PagedResponse.of(
                paymentRepository.findAllByGymId(currentGymId(), pageable)
                        .map(this::toResponse));
    }

    public PagedResponse<PaymentResponse> getPaymentsByMember(UUID memberId, Pageable pageable) {
        return PagedResponse.of(
                paymentRepository.findAllByGymIdAndMemberId(currentGymId(), memberId, pageable)
                        .map(this::toResponse));
    }

    public BigDecimal getMonthlyRevenue() {
        UUID gymId = currentGymId();
        Instant from = Instant.now().truncatedTo(ChronoUnit.DAYS)
                .minus(30, ChronoUnit.DAYS);
        Instant to = Instant.now();
        BigDecimal revenue = paymentRepository.sumRevenueByGymIdAndDateRange(gymId, from, to);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private UUID currentGymId() {
        String id = TenantContext.getCurrentGymId();
        if (id == null) throw new CrossTenantAccessException();
        return UUID.fromString(id);
    }

    private PaymentResponse toResponse(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setId(p.getId());
        r.setGymId(p.getGymId());
        r.setMemberId(p.getMemberId());
        r.setSubscriptionId(p.getSubscriptionId());
        r.setAmount(p.getAmount());
        r.setDiscountAmount(p.getDiscountAmount());
        r.setTaxAmount(p.getTaxAmount());
        r.setNetAmount(p.getNetAmount());
        r.setPaymentMethod(p.getPaymentMethod());
        r.setPaymentStatus(p.getPaymentStatus());
        r.setTransactionId(p.getTransactionId());
        r.setReferenceNumber(p.getReferenceNumber());
        r.setPaymentDate(p.getPaymentDate());
        r.setNotes(p.getNotes());
        r.setCreatedAt(p.getCreatedAt());
        return r;
    }
}
