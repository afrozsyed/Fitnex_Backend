package com.gymsaas.attendance.controller;

import com.gymsaas.attendance.dto.AttendanceResponse;
import com.gymsaas.attendance.service.AttendanceService;
import com.gymsaas.common.response.ApiResponse;
import com.gymsaas.common.response.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Member check-in/check-out and attendance reports")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/check-in/{memberId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Check in a member")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkIn(
            @PathVariable UUID memberId,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success("Check-in recorded",
                attendanceService.checkIn(memberId, notes)));
    }

    @PostMapping("/check-out/{memberId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Check out a member")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkOut(@PathVariable UUID memberId) {
        return ResponseEntity.ok(ApiResponse.success("Check-out recorded",
                attendanceService.checkOut(memberId)));
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get attendance history for a member")
    public ResponseEntity<ApiResponse<PagedResponse<AttendanceResponse>>> getMemberAttendance(
            @PathVariable UUID memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getMemberAttendance(memberId,
                        PageRequest.of(page, size, Sort.by("checkInTime").descending()))));
    }

    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get attendance report for a specific date (defaults to today)")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getDailyReport(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getDailyAttendance(date)));
    }
}
