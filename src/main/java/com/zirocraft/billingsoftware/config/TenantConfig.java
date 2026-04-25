package com.zirocraft.billingsoftware.config;

import org.springframework.util.StringUtils;

public class TenantConfig {
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();

    public static void setStoreId(String storeId) {
        currentTenant.set(storeId);
    }

    public static String getStoreId() {
        String storeId = currentTenant.get();
        // Jika testing awal belum kirim Header, arahkan ke MAIN_STORE agar tidak crash
        return StringUtils.hasText(storeId) ? storeId : "MAIN_STORE";
    }

    public static void clear() {
        currentTenant.remove();
    }
}