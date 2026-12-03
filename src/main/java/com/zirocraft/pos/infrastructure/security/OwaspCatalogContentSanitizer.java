package com.zirocraft.pos.infrastructure.security;

import com.zirocraft.pos.core.catalog.application.port.CatalogContentSanitizer;
import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;
import org.springframework.stereotype.Component;

/**
 * Infrastructure adapter that applies the OWASP Java HTML Sanitizer policy
 * used by the legacy catalog write paths.
 */
@Component
public final class OwaspCatalogContentSanitizer implements CatalogContentSanitizer {

    private static final PolicyFactory POLICY = Sanitizers.BLOCKS;

    @Override
    public String sanitize(String untrustedContent) {
        if (untrustedContent == null) {
            return null;
        }
        return POLICY.sanitize(untrustedContent);
    }
}
