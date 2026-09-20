package com.zirocraft.billingsoftware.config;

import com.zirocraft.billingsoftware.exception.MissingStoreContextException;

/**
 * StoreContext: Thread-local store scope management.
 * - Menggantikan TenantConfig untuk mengelola scope toko secara eksplisit.
 * - Fail-Closed: Mengembalikan exception jika context kosong (tidak ada fallback ke store 1).
 * - Wajib panggil clear() di blok finally untuk mencegah memory leak.
 */
public class StoreContext {

    private static final ThreadLocal<Long> currentStore = new ThreadLocal<>();

    public static void setScope(Long storeId) {
        if (storeId == null) {
            throw new IllegalArgumentException("Store ID cannot be null");
        }
        currentStore.set(storeId);
    }

    public static Long getStoreId() {
        Long storeId = currentStore.get();
        if (storeId == null) {
            throw new MissingStoreContextException(
                    "Store context not set. Request must have valid authentication with explicit store scope."
            );
        }
        return storeId;
    }

    public static void clear() {
        currentStore.remove();
    }

    public static Long getStoreIdIfPresent() {
        return currentStore.get();
    }
}