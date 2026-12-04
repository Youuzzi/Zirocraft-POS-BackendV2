package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {
    private static final long MAX_FILE_SIZE = 2L * 1024L * 1024L;
    private static final String PUBLIC_PREFIX = "/uploads/";
    private static final Map<String, String> EXTENSIONS_BY_MIME = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png",
            "image/webp", ".webp", "image/gif", ".gif");
    private final Path configuredUploadDirectory;
    private final Tika tika = new Tika();

    public FileUploadServiceImpl(
            @Value("$" + "{app.upload.dir:uploads}") String uploadDirectory) {
        this.configuredUploadDirectory = com.zirocraft.billingsoftware.config.UploadDirectoryResolver
                .resolve(uploadDirectory);
    }

    @Override
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException("File tidak boleh kosong!");
        if (file.getSize() > MAX_FILE_SIZE) throw new BusinessException("Ukuran file maksimal adalah 2MB!");

        final String detectedType;
        try (InputStream input = file.getInputStream()) {
            detectedType = tika.detect(input).toLowerCase();
        } catch (IOException exception) {
            throw new BusinessException("Gagal memvalidasi file yang diunggah.");
        }

        String extension = EXTENSIONS_BY_MIME.get(detectedType);
        if (extension == null) {
            throw new BusinessException("Hanya file gambar JPG, PNG, WEBP, atau GIF yang diizinkan!");
        }

        Path destination = null;
        try {
            Path root = uploadRoot();
            String fileName = UUID.randomUUID() + extension;
            destination = root.resolve(fileName).normalize();
            if (!destination.startsWith(root) || destination.equals(root)) {
                throw new BusinessException("Lokasi penyimpanan file tidak valid.");
            }
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, destination);
            }
            return PUBLIC_PREFIX + fileName;
        } catch (BusinessException exception) {
            throw exception;
        } catch (IOException exception) {
            cleanupPartialUpload(destination, exception);
            log.error("Unable to store uploaded image: {}", exception.getClass().getSimpleName());
            throw new BusinessException("Sistem gagal menyimpan file ke server.");
        }
    }

    @Override
    public boolean deleteFile(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith(PUBLIC_PREFIX)) return false;
        String fileName = imageUrl.substring(PUBLIC_PREFIX.length());
        if (fileName.isBlank() || fileName.equals(".") || fileName.equals("..")
                || fileName.contains("/") || fileName.contains("\\\\")) return false;
        try {
            Path root = uploadRoot();
            Path candidate = root.resolve(fileName).normalize();
            if (!candidate.startsWith(root) || candidate.equals(root)
                    || Files.isSymbolicLink(candidate)) return false;
            // Treat an already-absent file as successful cleanup so retries are idempotent.
            if (Files.notExists(candidate, LinkOption.NOFOLLOW_LINKS)) return true;
            return Files.deleteIfExists(candidate);
        } catch (IOException exception) {
            log.error("Unable to delete uploaded image: {}", exception.getClass().getSimpleName());
            return false;
        }
    }

    private void cleanupPartialUpload(Path destination, IOException uploadFailure) {
        if (destination == null) return;
        try {
            Files.deleteIfExists(destination);
        } catch (IOException cleanupFailure) {
            uploadFailure.addSuppressed(cleanupFailure);
            log.error("Unable to remove partial uploaded image after a failed write", cleanupFailure);
        }
    }

    private Path uploadRoot() throws IOException {
        Files.createDirectories(configuredUploadDirectory);
        return configuredUploadDirectory.toRealPath();
    }
}
