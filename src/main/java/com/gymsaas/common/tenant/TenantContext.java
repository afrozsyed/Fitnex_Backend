package com.gymsaas.common.tenant;

/**
 * Thread-local holder for the current tenant (gym) context.
 * <p>
 * Set by {@code JwtAuthenticationFilter} on every authenticated request,
 * and cleared in the filter's finally block to prevent context leakage
 * across requests in the thread pool.
 * <p>
 * All service layer methods should call {@link #getCurrentGymId()} to
 * obtain the scoped gym ID for multi-tenant data isolation.
 */
public final class TenantContext {

    private TenantContext() { /* utility class */ }

    private static final ThreadLocal<String> CURRENT_GYM_ID = new InheritableThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_USER_ID = new InheritableThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_USER_ROLE = new InheritableThreadLocal<>();

    public static void setCurrentGymId(String gymId) {
        CURRENT_GYM_ID.set(gymId);
    }

    public static String getCurrentGymId() {
        return CURRENT_GYM_ID.get();
    }

    public static void setCurrentUserId(String userId) {
        CURRENT_USER_ID.set(userId);
    }

    public static String getCurrentUserId() {
        return CURRENT_USER_ID.get();
    }

    public static void setCurrentUserRole(String role) {
        CURRENT_USER_ROLE.set(role);
    }

    public static String getCurrentUserRole() {
        return CURRENT_USER_ROLE.get();
    }

    /**
     * MUST be called in the filter's finally block to prevent
     * thread-local leaks in thread pool environments.
     */
    public static void clear() {
        CURRENT_GYM_ID.remove();
        CURRENT_USER_ID.remove();
        CURRENT_USER_ROLE.remove();
    }
}
