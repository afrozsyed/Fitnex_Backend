package com.gymsaas.notification.service;

import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.notification.dto.SendNotificationRequest;
import com.gymsaas.notification.entity.Notification;
import com.gymsaas.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Notification service — stub implementation.
 * Extend with actual email/SMS provider (SendGrid, Twilio, etc.)
 * by implementing a NotificationSender interface.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification send(SendNotificationRequest request) {
        UUID gymId = currentGymId();

        Notification notification = Notification.builder()
                .gymId(gymId)
                .title(request.getTitle())
                .message(request.getMessage())
                .type(request.getType())
                .targetRole(request.getTargetRole())
                .targetMemberId(request.getTargetMemberId())
                .isBroadcast(request.isBroadcast())
                .sentAt(Instant.now())
                .createdBy(TenantContext.getCurrentUserId())
                .build();

        notification = notificationRepository.save(notification);

        // TODO: Dispatch to actual notification channel based on type
        // notificationSender.send(notification);
        log.info("[Gym:{}] Notification sent: {} (type: {})",
                gymId, notification.getId(), notification.getType());

        return notification;
    }

    public PagedResponse<Notification> getLogs(Pageable pageable) {
        return PagedResponse.of(
                notificationRepository.findAllByGymIdOrderByCreatedAtDesc(
                        currentGymId(), pageable));
    }

    private UUID currentGymId() {
        String id = TenantContext.getCurrentGymId();
        if (id == null) throw new CrossTenantAccessException();
        return UUID.fromString(id);
    }
}
