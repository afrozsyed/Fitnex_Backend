package com.gymsaas.payment.repository;

import com.gymsaas.payment.entity.Payment;
import com.gymsaas.payment.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByGymIdAndId(UUID gymId, UUID id);

    Page<Payment> findAllByGymId(UUID gymId, Pageable pageable);

    Page<Payment> findAllByGymIdAndMemberId(UUID gymId, UUID memberId, Pageable pageable);

    Page<Payment> findAllByGymIdAndPaymentStatus(UUID gymId, PaymentStatus status, Pageable pageable);

    @Query("SELECT SUM(p.netAmount) FROM Payment p WHERE p.gymId = :gymId " +
           "AND p.paymentStatus = 'COMPLETED' " +
           "AND p.paymentDate BETWEEN :from AND :to")
    BigDecimal sumRevenueByGymIdAndDateRange(
            @Param("gymId") UUID gymId,
            @Param("from") Instant from,
            @Param("to") Instant to);

    @Query("SELECT p FROM Payment p WHERE p.gymId = :gymId " +
           "AND p.paymentDate BETWEEN :from AND :to " +
           "ORDER BY p.paymentDate DESC")
    List<Payment> findPaymentsByDateRange(
            @Param("gymId") UUID gymId,
            @Param("from") Instant from,
            @Param("to") Instant to);

    long countByGymIdAndPaymentStatus(UUID gymId, PaymentStatus status);
}
