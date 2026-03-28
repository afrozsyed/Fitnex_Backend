package com.gymsaas.payment.controller;

import com.gymsaas.common.response.ApiResponse;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.payment.dto.PaymentResponse;
import com.gymsaas.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment records and revenue")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'STAFF')")
    @Operation(summary = "Get all payments for the gym")
    public ResponseEntity<ApiResponse<PagedResponse<PaymentResponse>>> getAllPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getPaymentsByGym(
                        PageRequest.of(page, size, Sort.by("paymentDate").descending()))));
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'STAFF')")
    @Operation(summary = "Get payment by ID")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(@PathVariable UUID paymentId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentById(paymentId)));
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'STAFF')")
    @Operation(summary = "Get all payments for a specific member")
    public ResponseEntity<ApiResponse<PagedResponse<PaymentResponse>>> getMemberPayments(
            @PathVariable UUID memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getPaymentsByMember(memberId,
                        PageRequest.of(page, size, Sort.by("paymentDate").descending()))));
    }

    @GetMapping("/revenue/monthly")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Get total revenue for the last 30 days")
    public ResponseEntity<ApiResponse<BigDecimal>> getMonthlyRevenue() {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getMonthlyRevenue()));
    }
}
