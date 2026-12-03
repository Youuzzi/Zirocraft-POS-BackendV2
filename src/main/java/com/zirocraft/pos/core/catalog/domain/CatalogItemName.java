package com.zirocraft.pos.core.catalog.domain;

import java.util.Objects;

/**
 * A non-empty display name for a shared catalog item.
 *
 * <p>This is intentionally only a naming primitive, not a universal product
 * aggregate. Vertical-specific attributes and product identity remain
 * governed by the catalog model decision. No maximum length or normalization
 * policy is inferred from the legacy request contract.
 */
public record CatalogItemName(String value) {

    public CatalogItemName {
        Objects.requireNonNull(value, "Catalog item name must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Catalog item name must not be blank");
        }
    }
}
