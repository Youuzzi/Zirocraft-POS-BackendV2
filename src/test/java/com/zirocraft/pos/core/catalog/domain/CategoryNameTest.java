package com.zirocraft.pos.core.catalog.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoryNameTest {

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class, () -> new CategoryName(null));
    }

    @Test
    void rejectsEmptyOrWhitespaceOnlyName() {
        assertThrows(IllegalArgumentException.class, () -> new CategoryName(""));
        assertThrows(IllegalArgumentException.class, () -> new CategoryName("   \t\n"));
    }

    @Test
    void preservesTheSuppliedNonBlankValueWithoutInventingNormalization() {
        String value = "  Minuman — Kopi  ";

        assertEquals(value, new CategoryName(value).value());
    }

    @Test
    void acceptsUnicodeNames() {
        assertEquals("飲み物", new CategoryName("飲み物").value());
    }
}
