package com.zirocraft.ziropos.core.store.domain;

import java.util.Objects;

/**
 * Opaque identifier for a POS store.
 *
 * <p>The value is intentionally not coupled to a database column type or
 * identifier-generation strategy. The tenant/store relationship remains
 * subject to the relevant owner decision.
 */
public record StoreId(String value) {

    public StoreId {
        Objects.requireNonNull(value, "Store ID must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Store ID must not be blank");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
