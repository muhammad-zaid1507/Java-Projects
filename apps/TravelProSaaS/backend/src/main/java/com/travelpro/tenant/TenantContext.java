package com.travelpro.tenant;

/**
 * Holds the current tenant (agency) id for the duration of a request, on the request thread.
 * The JWT filter sets this after authenticating; services read it to scope every query.
 */
public final class TenantContext {

    private static final ThreadLocal<Long> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(Long tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static Long getTenantId() {
        return CURRENT_TENANT.get();
    }

    /** Returns the tenant id or throws if none is bound (programming error / unauthenticated). */
    public static Long requireTenantId() {
        Long id = CURRENT_TENANT.get();
        if (id == null) {
            throw new IllegalStateException("No tenant bound to the current request");
        }
        return id;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
