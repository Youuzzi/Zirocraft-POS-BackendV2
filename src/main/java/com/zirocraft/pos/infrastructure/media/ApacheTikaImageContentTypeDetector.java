package com.zirocraft.pos.infrastructure.media;

import com.zirocraft.pos.core.media.application.port.ImageContentTypeDetector;
import org.apache.tika.Tika;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * Apache Tika adapter that identifies media types from stream content.
 */
@Component
public final class ApacheTikaImageContentTypeDetector implements ImageContentTypeDetector {

    private final Tika tika;

    public ApacheTikaImageContentTypeDetector() {
        this(new Tika());
    }

    ApacheTikaImageContentTypeDetector(Tika tika) {
        this.tika = Objects.requireNonNull(tika, "tika must not be null");
    }

    @Override
    public String detectContentType(InputStream content) throws IOException {
        if (content == null) {
            throw new IllegalArgumentException("content must not be null");
        }
        return tika.detect(content);
    }
}
