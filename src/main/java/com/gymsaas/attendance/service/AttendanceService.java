package com.gymsaas.attendance.service;

import com.gymsaas.attendance.dto.AttendanceResponse;
import com.gymsaas.attendance.entity.Attendance;
import com.gymsaas.attendance.repository.AttendanceRepository;
import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.exception.ResourceNotFoundException;
import com.gymsaas.common.exception.ValidationException;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.member.entity.Member;
import com.gymsaas.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public AttendanceResponse checkIn(UUID memberId, String notes) {
        UUID gymId = currentGymId();

        Member member = memberRepository.findByGymIdAndId(gymId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", "id", memberId));

        // Prevent duplicate check-in on same day
        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneId.of("UTC")).toInstant();
        if (attendanceRepository.findOpenCheckIn(gymId, memberId, startOfDay).isPresent()) {
            throw new ValidationException("Member is already checked in. Please check out first.");
        }

        Attendance attendance = Attendance.builder()
                .gymId(gymId)
                .memberId(memberId)
                .checkInTime(Instant.now())
                .notes(notes)
                .checkedInBy(currentUserId())
                .build();

        attendance = attendanceRepository.save(attendance);
        log.info("Member {} checked in to gym {}", memberId, gymId);
        return toResponse(attendance, member.getFullName());
    }

    @Transactional
    public AttendanceResponse checkOut(UUID memberId) {
        UUID gymId = currentGymId();

        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneId.of("UTC")).toInstant();
        Attendance attendance = attendanceRepository.findOpenCheckIn(gymId, memberId, startOfDay)
                .orElseThrow(() -> new ValidationException(
                        "No open check-in found for this member today"));

        attendance.checkOut(Instant.now());
        attendance.setUpdatedAt(Instant.now());
        attendance = attendanceRepository.save(attendance);

        log.info("Member {} checked out from gym {} (duration: {}min)",
                memberId, gymId, attendance.getDurationMinutes());
        return toResponse(attendance, null);
    }

    public PagedResponse<AttendanceResponse> getMemberAttendance(UUID memberId, Pageable pageable) {
        UUID gymId = currentGymId();
        memberRepository.findByGymIdAndId(gymId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", "id", memberId));
        return PagedResponse.of(
                attendanceRepository.findAllByGymIdAndMemberId(gymId, memberId, pageable)
                        .map(a -> toResponse(a, null)));
    }

    public List<AttendanceResponse> getDailyAttendance(LocalDate date) {
        UUID gymId = currentGymId();
        Instant from = date.atStartOfDay(ZoneId.of("UTC")).toInstant();
        Instant to = from.plus(1, ChronoUnit.DAYS);
        return attendanceRepository.findAttendanceByDateRange(gymId, from, to)
                .stream().map(a -> toResponse(a, null)).collect(Collectors.toList());
    }

    // ----------------------------------------------------------------

    private UUID currentGymId() {
        String id = TenantContext.getCurrentGymId();
        if (id == null) throw new CrossTenantAccessException();
        return UUID.fromString(id);
    }

    private UUID currentUserId() {
        String id = TenantContext.getCurrentUserId();
        return id != null ? UUID.fromString(id) : null;
    }

    private AttendanceResponse toResponse(Attendance a, String memberName) {
        AttendanceResponse r = new AttendanceResponse();
        r.setId(a.getId());
        r.setGymId(a.getGymId());
        r.setMemberId(a.getMemberId());
        r.setMemberName(memberName);
        r.setCheckInTime(a.getCheckInTime());
        r.setCheckOutTime(a.getCheckOutTime());
        r.setDurationMinutes(a.getDurationMinutes());
        r.setNotes(a.getNotes());
        r.setCreatedAt(a.getCreatedAt());
        return r;
    }
}
