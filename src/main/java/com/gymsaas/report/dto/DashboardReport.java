package com.gymsaas.report.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class DashboardReport {
    private long totalMembers;
    private long activeMembers;
    private long expiredMembers;
    private long todayCheckIns;
    private long activeSubscriptions;
    private BigDecimal monthlyRevenue;
    private BigDecimal totalRevenue;
    private long expiringWithin7Days;
    private LocalDate reportDate;
}
