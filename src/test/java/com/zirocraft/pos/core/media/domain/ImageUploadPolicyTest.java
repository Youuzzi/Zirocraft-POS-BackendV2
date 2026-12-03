package com.zirocraft.pos.core.media.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImageUploadPolicyTest {

    @Test
    void acceptsEveryContentTypeAllowedByTheLegacyUploadContract() {
        assertDoesNotThrow(() -> ImageUploadPolicy.validate(1, "image/jpeg"));
        assertDoesNotThrow(() -> ImageUploadPolicy.validate(1, "image/png"));
        assertDoesNotThrow(() -> ImageUploadPolicy.validate(1, "image/webp"));
        assertDoesNotThrow(() -> ImageUploadPolicy.validate(1, "image/gif"));
    }

    @Test
    void acceptsTheExactTwoMebibyteBoundary() {
        assertDoesNotThrow(() ->
                ImageUploadPolicy.validate(ImageUploadPolicy.MAX_FILE_SIZE_BYTES, "image/png"));
    }

    @Test
    void rejectsEmptyAndNegativeContentLengths() {
        assertThrows(IllegalArgumentException.class,
                () -> ImageUploadPolicy.validate(0, "image/png"));
        assertThrows(IllegalArgumentException.class,
                () -> ImageUploadPolicy.validate(-1, "image/png"));
    }

    @Test
    void rejectsContentLargerThanTwoMebibytes() {
        assertThrows(IllegalArgumentException.class,
                () -> ImageUploadPolicy.validate(ImageUploadPolicy.MAX_FILE_SIZE_BYTES + 1, "image/png"));
    }

    @Test
    void rejectsUnsupportedOrMissingDetectedContentTypes() {
        assertThrows(IllegalArgumentException.class, () -> ImageUploadPolicy.validate(1, "text/html"));
        assertThrows(IllegalArgumentException.class, () -> ImageUploadPolicy.validate(1, null));
    }

    @Test
    void comparesDetectedContentTypeCaseInsensitively() {
        assertDoesNotThrow(() -> ImageUploadPolicy.validate(1, "IMAGE/PNG"));
    }
}
