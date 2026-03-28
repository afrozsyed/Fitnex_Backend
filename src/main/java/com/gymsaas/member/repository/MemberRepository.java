package com.gymsaas.member.repository;

import com.gymsaas.member.entity.Member;
import com.gymsaas.member.enums.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MemberRepository extends JpaRepository<Member, UUID> {

    Optional<Member> findByGymIdAndId(UUID gymId, UUID id);

    boolean existsByGymIdAndPhone(UUID gymId, String phone);

    boolean existsByGymIdAndMemberCode(UUID gymId, String memberCode);

    Page<Member> findAllByGymId(UUID gymId, Pageable pageable);

    Page<Member> findAllByGymIdAndStatus(UUID gymId, MemberStatus status, Pageable pageable);

    @Query("SELECT m FROM Member m WHERE m.gymId = :gymId AND " +
           "(LOWER(m.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(m.lastName)  LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " m.phone            LIKE CONCAT('%', :search, '%') OR " +
           " LOWER(m.email)     LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(m.memberCode) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Member> searchMembers(@Param("gymId") UUID gymId,
                               @Param("search") String search,
                               Pageable pageable);

    long countByGymId(UUID gymId);

    long countByGymIdAndStatus(UUID gymId, MemberStatus status);
}
