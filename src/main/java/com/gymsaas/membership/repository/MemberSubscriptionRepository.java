package com.gymsaas.membership.repository;

import com.gymsaas.membership.entity.MemberSubscription;
import com.gymsaas.membership.enums.MembershipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MemberSubscriptionRepository extends JpaRepository<MemberSubscription, UUID> {

    Optional<MemberSubscription> findByGymIdAndId(UUID gymId, UUID id);

    Page<MemberSubscription> findAllByGymId(UUID gymId, Pageable pageable);

    Page<MemberSubscription> findAllByGymIdAndStatus(UUID gymId, MembershipStatus status, Pageable pageable);

    Page<MemberSubscription> findAllByGymIdAndMemberId(UUID gymId, UUID memberId, Pageable pageable);

    @Query("SELECT ms FROM MemberSubscription ms WHERE ms.gymId = :gymId " +
           "AND ms.memberId = :memberId AND ms.status = 'ACTIVE' " +
           "AND ms.endDate >= CURRENT_DATE ORDER BY ms.endDate DESC")
    Optional<MemberSubscription> findActiveMemberSubscription(
            @Param("gymId") UUID gymId, @Param("memberId") UUID memberId);

    @Query("SELECT ms FROM MemberSubscription ms WHERE ms.gymId = :gymId " +
           "AND ms.status = 'ACTIVE' " +
           "AND ms.endDate BETWEEN :from AND :to")
    List<MemberSubscription> findExpiringSoon(
            @Param("gymId") UUID gymId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT ms FROM MemberSubscription ms WHERE ms.gymId = :gymId " +
           "AND ms.status = 'ACTIVE' " +
           "AND ms.endDate < CURRENT_DATE")
    List<MemberSubscription> findExpiredSubscriptions(@Param("gymId") UUID gymId);

    long countByGymIdAndStatus(UUID gymId, MembershipStatus status);
}
