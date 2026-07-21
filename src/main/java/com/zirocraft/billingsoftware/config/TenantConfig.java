package com.zirocraft.billingsoftware.config;

public class TenantConfig {
    private static final ThreadLocal<Long> currentStore = new ThreadLocal<>();

    public static void setStoreId(Long storeId) {
        currentStore.set(storeId);
    }

    public static Long getStoreId() {
        Long storeId = currentStore.get();
        return storeId != null ? storeId : 1L;
    }

    public static void clear() {
        currentStore.remove();
    }
}