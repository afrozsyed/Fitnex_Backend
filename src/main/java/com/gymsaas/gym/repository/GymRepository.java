package com.gymsaas.gym.repository;

import com.gymsaas.gym.entity.Gym;
import com.gymsaas.gym.enums.GymStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GymRepository extends JpaRepository<Gym, UUID> {

    Optional<Gym> findBySlug(String slug);

    Optional<Gym> findByEmail(String email);

    boolean existsBySlug(String slug);

    boolean existsByEmail(String email);

    Page<Gym> findAllByStatus(GymStatus status, Pageable pageable);

    Page<Gym> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
