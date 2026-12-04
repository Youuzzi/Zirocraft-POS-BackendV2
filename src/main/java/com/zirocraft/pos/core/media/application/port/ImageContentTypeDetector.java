package com.zirocraft.pos.core.media.application.port;

import java.io.IOException;
import java.io.InputStream;

/**
 * Detects a media type from uploaded bytes rather than client-supplied metadata.
 */
@FunctionalInterface
public interface ImageContentTypeDetector {

    /**
     * Detects the content type represented by the supplied byte stream.
     *
     * @param content uploaded content; must not be null
     * @return detected media type, or a generic type when the content is unknown
     * @throws IOException when the stream cannot be read
     * @throws IllegalArgumentException when content is null
     */
    String detectContentType(InputStream content) throws IOException;
}
