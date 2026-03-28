package com.gymsaas.notification.controller;

import com.gymsaas.common.response.ApiResponse;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.notification.dto.SendNotificationRequest;
import com.gymsaas.notification.entity.Notification;
import com.gymsaas.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Send and view notification logs")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Send a notification to members or staff")
    public ResponseEntity<ApiResponse<Notification>> sendNotification(
            @Valid @RequestBody SendNotificationRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Notification sent",
                notificationService.send(request)));
    }

    @GetMapping("/logs")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Get notification logs for the gym")
    public ResponseEntity<ApiResponse<PagedResponse<Notification>>> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getLogs(PageRequest.of(page, size))));
    }
}
