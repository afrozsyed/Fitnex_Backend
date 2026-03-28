package com.gymsaas.audit.repository;

import com.gymsaas.audit.entity.AuditLog;
import com.gymsaas.audit.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    Page<AuditLog> findAllByGymIdOrderByCreatedAtDesc(UUID gymId, Pageable pageable);

    Page<AuditLog> findAllByGymIdAndAction(UUID gymId, AuditAction action, Pageable pageable);

    Page<AuditLog> findAllByGymIdAndEntityType(UUID gymId, String entityType, Pageable pageable);
}
