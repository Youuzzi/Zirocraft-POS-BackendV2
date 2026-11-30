package com.zirocraft.ziropos.core.store.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreIdTest {

    @Test
    void acceptsNonBlankOpaqueIdentifier() {
        StoreId storeId = new StoreId("store-001");

        assertEquals("store-001", storeId.value());
        assertEquals("store-001", storeId.toString());
    }

    @Test
    void rejectsBlankIdentifier() {
        assertThrows(IllegalArgumentException.class, () -> new StoreId("  "));
    }

    @Test
    void rejectsNullIdentifier() {
        assertThrows(NullPointerException.class, () -> new StoreId(null));
    }
}
