package com.gymsaas.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a user attempts to access data belonging to a different tenant.
 * This is a critical security violation.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class CrossTenantAccessException extends RuntimeException {

    public CrossTenantAccessException() {
        super("Cross-tenant data access is strictly prohibited");
    }

    public CrossTenantAccessException(String message) {
        super(message);
    }
}
