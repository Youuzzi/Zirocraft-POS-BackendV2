package com.zirocraft.billingsoftware.config;

public class TenantConfig {

    private static final ThreadLocal<Long> currentStore =
            new ThreadLocal<>();

    public static void setStoreId(Long storeId) {
        currentStore.set(storeId);
    }

    public static Long getStoreId() {

        Long storeId = currentStore.get();

        if (storeId == null) {
            throw new IllegalStateException(
                    "[PHASE-1] TenantConfig.getStoreId() called "
                            + "without store context set. "
                            + "Tenant fallback is not allowed."
            );
        }

        return storeId;
    }

    public static void clear() {
        currentStore.remove();
    }
}

