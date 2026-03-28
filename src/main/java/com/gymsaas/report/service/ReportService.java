package com.gymsaas.report.service;

import com.gymsaas.attendance.repository.AttendanceRepository;
import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.member.enums.MemberStatus;
import com.gymsaas.member.repository.MemberRepository;
import com.gymsaas.membership.enums.MembershipStatus;
import com.gymsaas.membership.repository.MemberSubscriptionRepository;
import com.gymsaas.payment.repository.PaymentRepository;
import com.gymsaas.report.dto.DashboardReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final MemberRepository memberRepository;
    private final MemberSubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;

    public DashboardReport getDashboard() {
        UUID gymId = currentGymId();
        LocalDate today = LocalDate.now();

        long totalMembers    = memberRepository.countByGymId(gymId);
        long activeMembers   = memberRepository.countByGymIdAndStatus(gymId, MemberStatus.ACTIVE);
        long expiredMembers  = memberRepository.countByGymIdAndStatus(gymId, MemberStatus.EXPIRED);
        long activeSubs      = subscriptionRepository.countByGymIdAndStatus(gymId, MembershipStatus.ACTIVE);

        // Today's check-ins
        Instant startOfDay = today.atStartOfDay(ZoneId.of("UTC")).toInstant();
        Instant endOfDay   = startOfDay.plus(1, ChronoUnit.DAYS);
        long todayCheckIns = attendanceRepository.countByGymIdAndCheckInTimeBetween(gymId, startOfDay, endOfDay);

        // Expiring in 7 days
        long expiringIn7 = subscriptionRepository
                .findExpiringSoon(gymId, today, today.plusDays(7)).size();

        // Monthly revenue (last 30 days)
        Instant from30 = Instant.now().minus(30, ChronoUnit.DAYS);
        BigDecimal monthlyRevenue = paymentRepository.sumRevenueByGymIdAndDateRange(gymId, from30, Instant.now());

        return DashboardReport.builder()
                .totalMembers(totalMembers)
                .activeMembers(activeMembers)
                .expiredMembers(expiredMembers)
                .activeSubscriptions(activeSubs)
                .todayCheckIns(todayCheckIns)
                .expiringWithin7Days(expiringIn7)
                .monthlyRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO)
                .totalRevenue(BigDecimal.ZERO)  // extend as needed
                .reportDate(today)
                .build();
    }

    // ----------------------------------------------------------------

    private UUID currentGymId() {
        String id = TenantContext.getCurrentGymId();
        if (id == null) throw new CrossTenantAccessException();
        return UUID.fromString(id);
    }
}
