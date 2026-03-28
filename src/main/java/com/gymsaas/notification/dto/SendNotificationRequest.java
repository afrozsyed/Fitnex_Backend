package com.gymsaas.notification.dto;

import com.gymsaas.notification.enums.NotificationType;
import com.gymsaas.user.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class SendNotificationRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    private NotificationType type = NotificationType.IN_APP;
    private UserRole targetRole;
    private UUID targetMemberId;
    private boolean broadcast = false;
}
