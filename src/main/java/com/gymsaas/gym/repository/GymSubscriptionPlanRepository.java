package com.gymsaas.gym.repository;

import com.gymsaas.gym.entity.GymSubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GymSubscriptionPlanRepository extends JpaRepository<GymSubscriptionPlan, UUID> {
    List<GymSubscriptionPlan> findAllByIsActiveTrue();
}
