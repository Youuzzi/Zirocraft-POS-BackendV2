package com.zirocraft.pos.infrastructure.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwaspCatalogContentSanitizerTest {

    private final OwaspCatalogContentSanitizer sanitizer =
            new OwaspCatalogContentSanitizer();

    @Test
    void preservesNullInput() {
        assertNull(sanitizer.sanitize(null));
    }

    @Test
    void preservesSafeCatalogFormatting() {
        String sanitized = sanitizer.sanitize("<p>Fresh coffee</p>");

        assertNotNull(sanitized);
        assertTrue(sanitized.contains("Fresh coffee"));
        assertTrue(sanitized.contains("<p>"));
    }

    @Test
    void removesExecutableMarkupAndUnsafeLinks() {
        String sanitized = sanitizer.sanitize(
                "<p onclick=\"alert(1)\">Coffee</p>"
                        + "<script>alert(1)</script>"
                        + "<a href=\"javascript:alert(1)\">open</a>");

        assertFalse(sanitized.toLowerCase().contains("<script"));
        assertFalse(sanitized.toLowerCase().contains("onclick"));
        assertFalse(sanitized.toLowerCase().contains("javascript:"));
        assertTrue(sanitized.contains("Coffee"));
        assertTrue(sanitized.contains("open"));
    }
}
