package com.gymsaas.common.audit;

import com.gymsaas.common.tenant.TenantContext;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Provides the current auditor (user ID) to Spring Data JPA Auditing.
 * Uses TenantContext to extract the logged-in user's ID.
 */
@Component("auditorAwareImpl")
public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        String userId = TenantContext.getCurrentUserId();
        return Optional.ofNullable(userId != null ? userId : "system");
    }
}
