package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {

    // Konfigurasi Folder
    private final String UPLOAD_DIR = "uploads/";

    // Whitelist MIME Types yang diizinkan (Industrial Standard)
    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    // Maksimal Ukuran File: 2MB (Cegah DOS Attack melalui file besar)
    private static final long MAX_FILE_SIZE = 2L * 1024L * 1024L;

    @Override
    public String uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            log.error("[ZIRO-LOG ERROR] Gagal Upload: File kosong!");
            throw new BusinessException("File tidak boleh kosong!");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            log.error("[ZIRO-LOG ERROR] Security Alert: File terlalu besar ({} bytes)", file.getSize());
            throw new BusinessException("Ukuran file maksimal adalah 2MB!");
        }

        // --- SECURITY CORE: MIME SNIFFING WITH APACHE TIKA ---
        try (InputStream is = file.getInputStream()) {
            Tika tika = new Tika();
            String detectedType = tika.detect(is);

            log.info("[ZIRO-LOG] Scanning File... Detected MIME: {}", detectedType);

            if (!ALLOWED_TYPES.contains(detectedType.toLowerCase())) {
                log.error("[ZIRO-LOG CRITICAL] SECURITY BREACH ATTEMPT: User mencoba upload file berbahaya type {}", detectedType);
                throw new BusinessException("Hanya file gambar (JPG, PNG, WEBP) yang diizinkan!");
            }
        } catch (IOException e) {
            log.error("[ZIRO-LOG ERROR] Gagal membaca stream file: {}", e.getMessage());
            throw new RuntimeException("Gagal memvalidasi keamanan file.");
        }

        try {
            // Path Absolute berdasarkan User Directory (Project Root)
            Path root = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);

            // Buat folder jika belum ada
            if (!Files.exists(root)) {
                Files.createDirectories(root);
                log.info("[ZIRO-LOG] Folder uploads berhasil dibuat.");
            }

            // Sanitasi Nama File: UUID + Nama Asli (Tanpa spasi)
            String cleanOriginalName = file.getOriginalFilename() != null ?
                    file.getOriginalFilename().replaceAll("\\s+", "_") : "unnamed_file";

            String fileName = UUID.randomUUID().toString() + "_" + cleanOriginalName;
            Path destination = root.resolve(fileName);

            // Simpan ke Disk
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            log.info("[ZIRO-LOG SUCCESS] File disimpan: {} Actor: System", fileName);

            // Kembalikan URL Relatif untuk Database & Frontend
            return "/uploads/" + fileName;

        } catch (Exception e) {
            log.error("[ZIRO-LOG ERROR] Gagal simpan file ke disk: {}", e.getMessage());
            throw new RuntimeException("Sistem gagal menyimpan file ke server.");
        }
    }

    @Override
    public boolean deleteFile(String imgUrl) {
        if (imgUrl == null || imgUrl.isEmpty() || !imgUrl.startsWith("/uploads/")) {
            return false;
        }

        try {
            // Hilangkan prefix /uploads/ untuk mendapatkan nama file asli
            String fileName = imgUrl.replace("/uploads/", "");
            Path filePath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR).resolve(fileName);

            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                log.info("[ZIRO-LOG] File berhasil dihapus dari storage: {}", fileName);
            }
            return deleted;
        } catch (Exception e) {
            log.error("[ZIRO-LOG ERROR] Gagal menghapus file {}: {}", imgUrl, e.getMessage());
            return false;
        }
    }
}