package com.gymsaas.attendance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Attendance record — check-in/check-out per member per visit.
 * Scoped to tenant via gym_id.
 */
@Entity
@Table(name = "attendance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "gym_id", nullable = false)
    private UUID gymId;

    @Column(name = "member_id", nullable = false)
    private UUID memberId;

    @Column(name = "check_in_time", nullable = false)
    @Builder.Default
    private Instant checkInTime = Instant.now();

    @Column(name = "check_out_time")
    private Instant checkOutTime;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "checked_in_by")
    private UUID checkedInBy;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    /** Calculate and set duration in minutes when checking out */
    public void checkOut(Instant checkOutTime) {
        this.checkOutTime = checkOutTime;
        if (this.checkInTime != null) {
            long seconds = checkOutTime.getEpochSecond() - this.checkInTime.getEpochSecond();
            this.durationMinutes = (int) (seconds / 60);
        }
    }
}
