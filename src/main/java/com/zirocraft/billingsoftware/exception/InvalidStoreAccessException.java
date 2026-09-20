package com.zirocraft.billingsoftware.exception;

/**
 * Thrown when store_id does not belong to authenticated tenant.
 * - Implements tenant boundary validation to ensure multi-tenant security.
 * - Prevents users from accessing stores outside their assigned tenant.
 */
public class InvalidStoreAccessException extends RuntimeException {

    public InvalidStoreAccessException(Long storeId, String tenantId) {
        super("Store " + storeId + " does not belong to tenant " + tenantId);
    }

    public InvalidStoreAccessException(String message) {
        super(message);
    }

    public InvalidStoreAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}