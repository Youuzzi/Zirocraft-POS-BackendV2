package com.zirocraft.pos.core.catalog.application.port;

/**
 * Sanitizes user-supplied catalog content before it is persisted or rendered.
 *
 * <p>The contract returns safe HTML, not guaranteed plain text. Callers must
 * still apply context-appropriate output encoding when rendering values.
 */
@FunctionalInterface
public interface CatalogContentSanitizer {

    /**
     * @param untrustedContent untrusted catalog content; {@code null} is preserved
     * @return sanitized content safe for the supported HTML policy
     */
    String sanitize(String untrustedContent);
}
