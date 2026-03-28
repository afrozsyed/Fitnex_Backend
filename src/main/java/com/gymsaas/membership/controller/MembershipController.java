package com.gymsaas.membership.controller;

import com.gymsaas.common.response.ApiResponse;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.membership.dto.*;
import com.gymsaas.membership.service.MembershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Membership", description = "Membership plans and member subscriptions")
public class MembershipController {

    private final MembershipService membershipService;

    // ======== Membership Plans ========

    @GetMapping("/api/v1/membership-plans")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get all active membership plans for the gym")
    public ResponseEntity<ApiResponse<List<MembershipPlanResponse>>> getPlans() {
        return ResponseEntity.ok(ApiResponse.success(membershipService.getActivePlans()));
    }

    @GetMapping("/api/v1/membership-plans/{planId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get a membership plan by ID")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> getPlan(@PathVariable UUID planId) {
        return ResponseEntity.ok(ApiResponse.success(membershipService.getPlanById(planId)));
    }

    @PostMapping("/api/v1/membership-plans")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Create a new membership plan")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> createPlan(
            @Valid @RequestBody CreateMembershipPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Plan created", membershipService.createPlan(request)));
    }

    @PutMapping("/api/v1/membership-plans/{planId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Update a membership plan")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> updatePlan(
            @PathVariable UUID planId,
            @Valid @RequestBody CreateMembershipPlanRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Plan updated",
                membershipService.updatePlan(planId, request)));
    }

    @DeleteMapping("/api/v1/membership-plans/{planId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Deactivate a membership plan")
    public ResponseEntity<ApiResponse<Void>> deletePlan(@PathVariable UUID planId) {
        membershipService.deletePlan(planId);
        return ResponseEntity.ok(ApiResponse.success("Plan deactivated"));
    }

    // ======== Member Subscriptions ========

    @PostMapping("/api/v1/subscriptions")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'STAFF')")
    @Operation(summary = "Subscribe a member to a plan (atomically creates subscription + payment)")
    public ResponseEntity<ApiResponse<MemberSubscriptionResponse>> subscribeMember(
            @Valid @RequestBody SubscribeMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Member subscribed successfully",
                        membershipService.subscribeMember(request)));
    }

    @GetMapping("/api/v1/members/{memberId}/subscriptions")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get all subscriptions for a member")
    public ResponseEntity<ApiResponse<PagedResponse<MemberSubscriptionResponse>>> getMemberSubscriptions(
            @PathVariable UUID memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var result = PagedResponse.of(
                membershipService.getMemberSubscriptions(memberId, PageRequest.of(page, size)));
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/api/v1/members/{memberId}/subscriptions/active")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get the current active subscription for a member, if any")
    public ResponseEntity<ApiResponse<MemberSubscriptionResponse>> getActiveSubscription(
            @PathVariable UUID memberId) {
        return ResponseEntity.ok(ApiResponse.success(
                membershipService.getActiveSubscription(memberId)));
    }
}
