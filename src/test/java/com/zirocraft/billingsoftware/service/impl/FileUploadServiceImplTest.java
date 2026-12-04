package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @Test void failedStreamCopyRemovesThePartiallyWrittenDestination() throws Exception {
        MultipartFile upload = failingOnSecondRead(ONE_PIXEL_PNG);
        assertThatThrownBy(() -> service.uploadFile(upload))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Sistem gagal menyimpan file ke server.");

        try (var files = Files.list(uploadDirectory)) {
            assertThat(files).isEmpty();
        }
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

    @Test void deleteTreatsAnAlreadyMissingFileAsSuccessfulCleanup() {
        assertThat(service.deleteFile("/uploads/already-removed.png")).isTrue();
    }

    @Test void deleteRejectsUrlsOutsideTheUploadNamespace() {
        assertThat(service.deleteFile("uploads/image.jpg")).isFalse();
        assertThat(service.deleteFile("/other/image.jpg")).isFalse();
        assertThat(service.deleteFile(null)).isFalse();
    }

    @Test void uploadRejectsEmptyFiles() {
        MockMultipartFile upload = new MockMultipartFile(
                "file", "empty.png", "image/png", new byte[0]);
        assertThatThrownBy(() -> service.uploadFile(upload)).isInstanceOf(BusinessException.class);
    }

    @Test void uploadRejectsFilesLargerThanTwoMebibytes() {
        MockMultipartFile upload = new MockMultipartFile(
                "file", "oversized.png", "image/png", new byte[2 * 1024 * 1024 + 1]);
        assertThatThrownBy(() -> service.uploadFile(upload)).isInstanceOf(BusinessException.class);
    }

    @Test void uploadRejectsSpoofedImageExtensionWhenContentIsNotAnAllowedImage() {
        MockMultipartFile upload = new MockMultipartFile(
                "file", "not-really-an-image.png", "image/png",
                "<html><script>alert(1)</script></html>".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertThatThrownBy(() -> service.uploadFile(upload)).isInstanceOf(BusinessException.class);
    }

    private MultipartFile failingOnSecondRead(byte[] content) {
        AtomicInteger streamRequests = new AtomicInteger();
        return new MultipartFile() {
            @Override public String getName() { return "file"; }
            @Override public String getOriginalFilename() { return "image.png"; }
            @Override public String getContentType() { return "image/png"; }
            @Override public boolean isEmpty() { return false; }
            @Override public long getSize() { return content.length; }
            @Override public byte[] getBytes() { return content.clone(); }
            @Override public InputStream getInputStream() {
                if (streamRequests.incrementAndGet() == 1) return new ByteArrayInputStream(content);
                return new FilterInputStream(new ByteArrayInputStream(content)) {
                    private int consumed;
                    @Override public int read() throws IOException {
                        if (consumed >= 24) throw new IOException("simulated storage stream failure");
                        int value = super.read();
                        if (value >= 0) consumed++;
                        return value;
                    }
                    @Override public int read(byte[] bytes, int offset, int length) throws IOException {
                        if (consumed >= 24) throw new IOException("simulated storage stream failure");
                        int allowed = Math.min(length, 24 - consumed);
                        int count = super.read(bytes, offset, allowed);
                        if (count > 0) consumed += count;
                        return count;
                    }
                };
            }
            @Override public void transferTo(File destination) throws IOException {
                Files.copy(getInputStream(), destination.toPath());
            }
        };
    }
}
