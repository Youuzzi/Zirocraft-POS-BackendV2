package com.zirocraft.pos.core.catalog.domain;

import java.util.Objects;

/**
 * A non-empty category display name.
 *
 * <p>This value object deliberately does not impose a maximum length or
 * normalization rule: the legacy request and V9 source audit do not establish
 * an approved product-level limit or canonical whitespace policy.
 * HTML sanitization is an application concern supplied through a port.
 */
public record CategoryName(String value) {

    public CategoryName {
        Objects.requireNonNull(value, "Category name must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Category name must not be blank");
        }
    }
}
