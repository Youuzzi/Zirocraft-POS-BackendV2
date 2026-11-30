package com.zirocraft.ziropos.core.tenant.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantIdTest {

    @Test
    void acceptsNonBlankOpaqueIdentifier() {
        TenantId tenantId = new TenantId("tenant-001");

        assertEquals("tenant-001", tenantId.value());
        assertEquals("tenant-001", tenantId.toString());
    }

    @Test
    void rejectsBlankIdentifier() {
        assertThrows(IllegalArgumentException.class, () -> new TenantId("  "));
    }

    @Test
    void rejectsNullIdentifier() {
        assertThrows(NullPointerException.class, () -> new TenantId(null));
    }
}
