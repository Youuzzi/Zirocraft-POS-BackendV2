package com.zirocraft.pos.core.catalog.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CatalogItemNameTest {

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class, () -> new CatalogItemName(null));
    }

    @Test
    void rejectsEmptyOrWhitespaceOnlyName() {
        assertThrows(IllegalArgumentException.class, () -> new CatalogItemName(""));
        assertThrows(IllegalArgumentException.class, () -> new CatalogItemName(" \t\n"));
    }

    @Test
    void preservesSuppliedNonBlankValue() {
        String value = "  Kopi Susu Gula Aren  ";

        assertEquals(value, new CatalogItemName(value).value());
    }

    @Test
    void acceptsUnicodeNames() {
        assertEquals("抹茶ラテ", new CatalogItemName("抹茶ラテ").value());
    }
}
