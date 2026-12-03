package com.zirocraft.pos.infrastructure.media;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApacheTikaImageContentTypeDetectorTest {

    private static final byte[] ONE_PIXEL_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/p4sAAAAASUVORK5CYII=");

    private final ApacheTikaImageContentTypeDetector detector =
            new ApacheTikaImageContentTypeDetector();

    @Test
    void detectsPngFromBytesWithoutRelyingOnAClientFilename() throws Exception {
        assertEquals("image/png",
                detector.detectContentType(new ByteArrayInputStream(ONE_PIXEL_PNG)));
    }

    @Test
    void detectsHtmlPayloadInsteadOfTrustingAnImageClaim() throws Exception {
        byte[] html = "<html><script>alert(1)</script></html>"
                .getBytes(StandardCharsets.UTF_8);

        assertEquals("text/html",
                detector.detectContentType(new ByteArrayInputStream(html)));
    }

    @Test
    void rejectsANullContentStream() {
        assertThrows(IllegalArgumentException.class, () -> detector.detectContentType(null));
    }
}
