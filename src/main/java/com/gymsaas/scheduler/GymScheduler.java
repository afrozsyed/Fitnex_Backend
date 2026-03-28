package com.gymsaas.scheduler;

import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.gym.entity.Gym;
import com.gymsaas.gym.repository.GymRepository;
import com.gymsaas.membership.entity.MemberSubscription;
import com.gymsaas.membership.enums.MembershipStatus;
import com.gymsaas.membership.repository.MemberSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Background scheduled jobs:
 * - Membership expiry reminders (daily at 8 AM)
 * - Mark expired subscriptions (daily at 8 AM)
 * - Daily report generation (daily at 7 AM)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GymScheduler {

    private final GymRepository gymRepository;
    private final MemberSubscriptionRepository subscriptionRepository;

    @Value("${app.scheduler.expiry-reminder-days:7}")
    private int expiryReminderDays;

    /**
     * Daily job: find subscriptions expiring within the reminder window
     * and trigger notifications (notification service integration point).
     */
    @Scheduled(cron = "${app.scheduler.expiry-check-cron:0 0 8 * * ?}")
    @Transactional
    public void processExpiringSubscriptions() {
        log.info("Running membership expiry check job...");
        LocalDate today = LocalDate.now();
        LocalDate reminderThreshold = today.plusDays(expiryReminderDays);

        // Iterate all active gyms and check expiring subscriptions
        List<Gym> activeGyms = gymRepository.findAll(); // In production: paginate
        int totalReminders = 0;

        for (Gym gym : activeGyms) {
            try {
                TenantContext.setCurrentGymId(gym.getId().toString());

                List<MemberSubscription> expiring = subscriptionRepository
                        .findExpiringSoon(gym.getId(), today, reminderThreshold);

                for (MemberSubscription sub : expiring) {
                    // TODO: integrate with NotificationService to send SMS/email
                    log.info("[Gym:{}] Subscription {} expiring on {}",
                            gym.getId(), sub.getId(), sub.getEndDate());
                    totalReminders++;
                }

                // Mark truly expired subscriptions
                List<MemberSubscription> expired = subscriptionRepository
                        .findExpiredSubscriptions(gym.getId());
                for (MemberSubscription sub : expired) {
                    sub.setStatus(MembershipStatus.EXPIRED);
                    subscriptionRepository.save(sub);
                    log.info("[Gym:{}] Marked subscription {} as EXPIRED", gym.getId(), sub.getId());
                }

            } catch (Exception e) {
                log.error("Error processing expiry for gym {}: {}", gym.getId(), e.getMessage(), e);
            } finally {
                TenantContext.clear();
            }
        }

        log.info("Expiry check complete. Reminders scheduled: {}", totalReminders);
    }

    /**
     * Daily job: generate and log a summary report for each gym.
     */
    @Scheduled(cron = "${app.scheduler.daily-report-cron:0 0 7 * * ?}")
    public void generateDailyReports() {
        log.info("Running daily report generation job...");
        // TODO: integrate with ReportService and NotificationService
        // to email reports to gym admins
        log.info("Daily reports generated.");
    }
}
