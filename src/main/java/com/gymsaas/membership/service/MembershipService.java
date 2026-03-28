package com.gymsaas.membership.service;

import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.exception.ResourceNotFoundException;
import com.gymsaas.common.exception.ValidationException;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.member.entity.Member;
import com.gymsaas.member.repository.MemberRepository;
import com.gymsaas.membership.dto.*;
import com.gymsaas.membership.entity.MemberSubscription;
import com.gymsaas.membership.entity.MembershipPlan;
import com.gymsaas.membership.enums.MembershipStatus;
import com.gymsaas.membership.repository.MemberSubscriptionRepository;
import com.gymsaas.membership.repository.MembershipPlanRepository;
import com.gymsaas.payment.entity.Payment;
import com.gymsaas.payment.enums.PaymentStatus;
import com.gymsaas.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Membership service handling plans and member subscriptions.
 * Subscribe operation is @Transactional - creates subscription + payment
 * atomically.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MembershipService {

    private final MembershipPlanRepository planRepository;
    private final MemberSubscriptionRepository subscriptionRepository;
    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;

    // ================================================================
    // MEMBERSHIP PLANS
    // ================================================================

    @Cacheable(value = "membership-plans", key = "#root.target.currentGymId()")
    public List<MembershipPlanResponse> getActivePlans() {
        UUID gymId = currentGymUUID();
        return planRepository.findAllByGymIdAndIsActiveTrueOrderBySortOrderAsc(gymId)
                .stream().map(this::toPlanResponse).collect(Collectors.toList());
    }

    public MembershipPlanResponse getPlanById(UUID planId) {
        MembershipPlan plan = findPlanInCurrentGym(planId);
        return toPlanResponse(plan);
    }

    @Transactional
    @CacheEvict(value = "membership-plans", key = "#root.target.currentGymId()")
    public MembershipPlanResponse createPlan(CreateMembershipPlanRequest request) {
        UUID gymId = currentGymUUID();

        if (planRepository.existsByGymIdAndNameIgnoreCase(gymId, request.getName())) {
            throw new ValidationException("A plan with this name already exists");
        }

        MembershipPlan plan = MembershipPlan.builder()
                .gymId(gymId)
                .name(request.getName())
                .description(request.getDescription())
                .durationDays(request.getDurationDays())
                .price(request.getPrice())
                .billingCycle(request.getBillingCycle())
                .maxFreezes(request.getMaxFreezes())
                .features(request.getFeatures())
                .sortOrder(request.getSortOrder())
                .isActive(true)
                .build();

        plan = planRepository.save(plan);
        log.info("Membership plan created: {} in gym {}", plan.getId(), gymId);
        return toPlanResponse(plan);
    }

    @Transactional
    @CacheEvict(value = "membership-plans", key = "#root.target.currentGymId()")
    public MembershipPlanResponse updatePlan(UUID planId, CreateMembershipPlanRequest request) {
        MembershipPlan plan = findPlanInCurrentGym(planId);
        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setDurationDays(request.getDurationDays());
        plan.setPrice(request.getPrice());
        plan.setBillingCycle(request.getBillingCycle());
        plan.setMaxFreezes(request.getMaxFreezes());
        plan.setFeatures(request.getFeatures());
        plan.setSortOrder(request.getSortOrder());
        plan = planRepository.save(plan);
        return toPlanResponse(plan);
    }

    @Transactional
    @CacheEvict(value = "membership-plans", key = "#root.target.currentGymId()")
    public void deletePlan(UUID planId) {
        MembershipPlan plan = findPlanInCurrentGym(planId);
        plan.setIsActive(false);
        planRepository.save(plan);
    }

    // ================================================================
    // MEMBER SUBSCRIPTIONS
    // ================================================================

    /**
     * Atomically creates a member subscription AND a payment record.
     * Both must succeed or neither is committed.
     */
    @Transactional
    public MemberSubscriptionResponse subscribeMember(SubscribeMemberRequest request) {
        UUID gymId = currentGymUUID();

        // Validate member belongs to this gym
        Member member = memberRepository.findByGymIdAndId(gymId, request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member", "id", request.getMemberId()));

        // Validate plan belongs to this gym
        MembershipPlan plan = planRepository.findByGymIdAndId(gymId, request.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Membership plan", "id", request.getPlanId()));

        if (!plan.getIsActive()) {
            throw new ValidationException("This membership plan is no longer active");
        }

        // Calculate net amount
        BigDecimal grossAmount = plan.getPrice();
        BigDecimal discountAmt = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        if (request.getDiscountPct() != null && request.getDiscountPct().compareTo(BigDecimal.ZERO) > 0) {
            discountAmt = grossAmount.multiply(request.getDiscountPct()).divide(BigDecimal.valueOf(100));
        }
        BigDecimal netAmount = grossAmount.subtract(discountAmt);

        // Create subscription
        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();
        LocalDate endDate = startDate.plusDays(plan.getDurationDays());

        MemberSubscription subscription = MemberSubscription.builder()
                .gymId(gymId)
                .memberId(member.getId())
                .plan(plan)
                .status(MembershipStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .discountPct(request.getDiscountPct())
                .discountAmount(discountAmt)
                .netAmount(netAmount)
                .notes(request.getNotes())
                .build();

        subscription = subscriptionRepository.save(subscription);

        // Create payment record atomically
        Payment payment = Payment.builder()
                .gymId(gymId)
                .memberId(member.getId())
                .subscriptionId(subscription.getId())
                .amount(grossAmount)
                .discountAmount(discountAmt)
                .netAmount(netAmount)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.COMPLETED)
                .transactionId(request.getTransactionId())
                .build();

        paymentRepository.save(payment);

        log.info("Member {} subscribed to plan {} in gym {} (sub: {})",
                member.getId(), plan.getId(), gymId, subscription.getId());

        return toSubscriptionResponse(subscription, member, plan);
    }

    public Page<MemberSubscriptionResponse> getMemberSubscriptions(UUID memberId, Pageable pageable) {
        UUID gymId = currentGymUUID();
        // Validate member belongs to this gym
        memberRepository.findByGymIdAndId(gymId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", "id", memberId));
        return subscriptionRepository.findAllByGymIdAndMemberId(gymId, memberId, pageable)
                .map(s -> toSubscriptionResponse(s, null, s.getPlan()));
    }

    public MemberSubscriptionResponse getActiveSubscription(UUID memberId) {
        UUID gymId = currentGymUUID();
        MemberSubscription sub = subscriptionRepository
                .findActiveMemberSubscription(gymId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active subscription found for member: " + memberId));
        return toSubscriptionResponse(sub, null, sub.getPlan());
    }

    // ================================================================
    // Helpers (public for SpEL in @Cacheable)
    // ================================================================

    public String currentGymId() {
        String gymId = TenantContext.getCurrentGymId();
        if (gymId == null)
            throw new CrossTenantAccessException("No tenant context");
        return gymId;
    }

    private UUID currentGymUUID() {
        return UUID.fromString(currentGymId());
    }

    private MembershipPlan findPlanInCurrentGym(UUID planId) {
        UUID gymId = currentGymUUID();
        return planRepository.findByGymIdAndId(gymId, planId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership plan", "id", planId));
    }

    private MembershipPlanResponse toPlanResponse(MembershipPlan plan) {
        MembershipPlanResponse r = new MembershipPlanResponse();
        r.setId(plan.getId());
        r.setGymId(plan.getGymId());
        r.setName(plan.getName());
        r.setDescription(plan.getDescription());
        r.setDurationDays(plan.getDurationDays());
        r.setPrice(plan.getPrice());
        r.setBillingCycle(plan.getBillingCycle());
        r.setMaxFreezes(plan.getMaxFreezes());
        r.setFeatures(plan.getFeatures());
        r.setIsActive(plan.getIsActive());
        r.setSortOrder(plan.getSortOrder());
        r.setCreatedAt(plan.getCreatedAt());
        return r;
    }

    private MemberSubscriptionResponse toSubscriptionResponse(
            MemberSubscription sub, Member member, MembershipPlan plan) {
        MemberSubscriptionResponse r = new MemberSubscriptionResponse();
        r.setId(sub.getId());
        r.setGymId(sub.getGymId());
        r.setMemberId(sub.getMemberId());
        if (member != null)
            r.setMemberName(member.getFullName());
        r.setPlanId(plan.getId());
        r.setPlanName(plan.getName());
        r.setStatus(sub.getStatus());
        r.setStartDate(sub.getStartDate());
        r.setEndDate(sub.getEndDate());
        r.setNetAmount(sub.getNetAmount());
        r.setFreezeCount(sub.getFreezeCount());
        r.setNotes(sub.getNotes());
        r.setCreatedAt(sub.getCreatedAt());
        if (sub.getEndDate() != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), sub.getEndDate());
            r.setDaysRemaining((int) Math.max(0, days));
        }
        return r;
    }
}
