package com.zirocraft.pos.core.media.domain;

import java.util.Locale;
import java.util.Set;

/**
 * Evidence-backed validation policy for uploaded image content.
 *
 * <p>The limits and media types mirror the existing POS legacy upload
 * contract. This policy is deliberately independent of multipart transport,
 * content detection, file storage, and public URL generation.
 */
public final class ImageUploadPolicy {

    public static final long MAX_FILE_SIZE_BYTES = 2L * 1024L * 1024L;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private ImageUploadPolicy() {
    }

    /**
     * Validates the byte size and already-detected media type of an image.
     *
     * @param sizeBytes actual uploaded byte count
     * @param detectedContentType media type detected from file content, not
     *                            supplied by the client
     * @throws IllegalArgumentException when the size or content type is not
     *                                  accepted by the legacy policy
     */
    public static void validate(long sizeBytes, String detectedContentType) {
        if (sizeBytes <= 0) {
            throw new IllegalArgumentException("Image must not be empty");
        }
        if (sizeBytes > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Image exceeds the 2 MiB limit");
        }
        if (detectedContentType == null
                || !ALLOWED_CONTENT_TYPES.contains(detectedContentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Unsupported image content type");
        }
    }
}
