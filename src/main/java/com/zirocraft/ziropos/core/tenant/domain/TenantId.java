package com.zirocraft.ziropos.core.tenant.domain;

import java.util.Objects;

/**
 * Opaque identifier for a POS tenant.
 *
 * <p>The value is intentionally not coupled to a database column type or
 * identifier-generation strategy. Persistence mapping belongs to the
 * tenant module's adapter and requires a separate schema decision.
 */
public record TenantId(String value) {

    public TenantId {
        Objects.requireNonNull(value, "Tenant ID must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Tenant ID must not be blank");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
