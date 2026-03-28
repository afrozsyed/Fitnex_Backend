package com.gymsaas.gym.repository;

import com.gymsaas.gym.entity.GymSubscription;
import com.gymsaas.gym.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GymSubscriptionRepository extends JpaRepository<GymSubscription, UUID> {

    @Query("SELECT gs FROM GymSubscription gs WHERE gs.gymId = :gymId " +
           "AND gs.status = 'ACTIVE' AND gs.endDate >= CURRENT_DATE " +
           "ORDER BY gs.endDate DESC")
    Optional<GymSubscription> findActiveSubscriptionByGymId(@Param("gymId") UUID gymId);

    List<GymSubscription> findAllByGymId(UUID gymId);

    @Query("SELECT gs FROM GymSubscription gs WHERE gs.status = 'ACTIVE' " +
           "AND gs.endDate BETWEEN :from AND :to")
    List<GymSubscription> findExpiringSoon(@Param("from") LocalDate from,
                                           @Param("to") LocalDate to);
}
