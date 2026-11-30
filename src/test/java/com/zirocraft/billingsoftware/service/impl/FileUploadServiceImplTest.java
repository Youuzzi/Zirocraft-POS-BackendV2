package com.zirocraft.billingsoftware.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import static org.assertj.core.api.Assertions.assertThat;

class FileUploadServiceImplTest {
    private static final byte[] ONE_PIXEL_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/p4sAAAAASUVORK5CYII=");
    @TempDir Path uploadDirectory;
    private FileUploadServiceImpl service;

    @BeforeEach void setUp() {
        service = new FileUploadServiceImpl(uploadDirectory.toString());
    }

    @Test void uploadUsesGeneratedNameInsteadOfUntrustedOriginalFilename() throws Exception {
        MockMultipartFile upload = new MockMultipartFile(
                "file", "../../outside-image.png", "image/png", ONE_PIXEL_PNG);
        String url = service.uploadFile(upload);
        assertThat(url).startsWith("/uploads/");
        String storedName = url.substring("/uploads/".length());
        assertThat(storedName).matches("[0-9a-f-]{36}\\.png");
        assertThat(Files.exists(uploadDirectory.resolve(storedName))).isTrue();
        assertThat(Files.exists(uploadDirectory.getParent().resolve("outside-image.png"))).isFalse();
    }

    @Test void deleteRejectsTraversalAndDoesNotTouchFilesOutsideUploadRoot() throws Exception {
        Path outsideFile = uploadDirectory.getParent().resolve("do-not-delete.txt");
        Files.writeString(outsideFile, "sentinel");
        assertThat(service.deleteFile("/uploads/../do-not-delete.txt")).isFalse();
        assertThat(service.deleteFile("/uploads/..\\do-not-delete.txt")).isFalse();
        assertThat(Files.readString(outsideFile)).isEqualTo("sentinel");
    }

    @Test void deleteRemovesAnExistingFileInsideUploadRoot() throws Exception {
        Path storedFile = uploadDirectory.resolve("legacy-image.jpg");
        Files.writeString(storedFile, "image-placeholder");
        assertThat(service.deleteFile("/uploads/legacy-image.jpg")).isTrue();
        assertThat(Files.exists(storedFile)).isFalse();
    }

    @Test void deleteRejectsUrlsOutsideTheUploadNamespace() {
        assertThat(service.deleteFile("uploads/image.jpg")).isFalse();
        assertThat(service.deleteFile("/other/image.jpg")).isFalse();
        assertThat(service.deleteFile(null)).isFalse();
    }
}
