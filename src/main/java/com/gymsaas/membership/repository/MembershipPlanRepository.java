package com.gymsaas.membership.repository;

import com.gymsaas.membership.entity.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, UUID> {

    List<MembershipPlan> findAllByGymIdAndIsActiveTrueOrderBySortOrderAsc(UUID gymId);

    List<MembershipPlan> findAllByGymId(UUID gymId);

    Optional<MembershipPlan> findByGymIdAndId(UUID gymId, UUID id);

    boolean existsByGymIdAndNameIgnoreCase(UUID gymId, String name);
}
