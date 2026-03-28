package com.gymsaas.attendance.repository;

import com.gymsaas.attendance.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    Optional<Attendance> findByGymIdAndId(UUID gymId, UUID id);

    Page<Attendance> findAllByGymId(UUID gymId, Pageable pageable);

    Page<Attendance> findAllByGymIdAndMemberId(UUID gymId, UUID memberId, Pageable pageable);

    /** Find today's open check-in (no checkout) for a member */
    @Query("SELECT a FROM Attendance a WHERE a.gymId = :gymId " +
           "AND a.memberId = :memberId " +
           "AND a.checkOutTime IS NULL " +
           "AND a.checkInTime >= :today " +
           "ORDER BY a.checkInTime DESC")
    Optional<Attendance> findOpenCheckIn(
            @Param("gymId") UUID gymId,
            @Param("memberId") UUID memberId,
            @Param("today") Instant today);

    @Query("SELECT a FROM Attendance a WHERE a.gymId = :gymId " +
           "AND a.checkInTime BETWEEN :from AND :to " +
           "ORDER BY a.checkInTime DESC")
    List<Attendance> findAttendanceByDateRange(
            @Param("gymId") UUID gymId,
            @Param("from") Instant from,
            @Param("to") Instant to);

    long countByGymIdAndCheckInTimeBetween(UUID gymId, Instant from, Instant to);
}
