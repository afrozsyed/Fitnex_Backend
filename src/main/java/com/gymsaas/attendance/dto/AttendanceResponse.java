package com.gymsaas.attendance.dto;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class AttendanceResponse {
    private UUID id;
    private UUID gymId;
    private UUID memberId;
    private String memberName;
    private Instant checkInTime;
    private Instant checkOutTime;
    private Integer durationMinutes;
    private String notes;
    private Instant createdAt;
}
