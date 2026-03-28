package com.gymsaas.user.repository;

import com.gymsaas.user.entity.User;
import com.gymsaas.user.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByGymIdAndEmail(UUID gymId, String email);

    Optional<User> findByEmail(String email);

    boolean existsByGymIdAndEmail(UUID gymId, String email);

    Page<User> findAllByGymId(UUID gymId, Pageable pageable);

    Page<User> findAllByGymIdAndStatus(UUID gymId, UserStatus status, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.gymId = :gymId AND " +
           "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(u.lastName)  LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(u.email)     LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> searchByGymId(@Param("gymId") UUID gymId,
                              @Param("search") String search,
                              Pageable pageable);

    Optional<User> findByGymIdAndId(UUID gymId, UUID id);

    long countByGymId(UUID gymId);
}
