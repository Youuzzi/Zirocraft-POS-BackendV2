package com.zirocraft.billingsoftware.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves the single filesystem root used by legacy upload writes and static delivery.
 *
 * <p>This preserves the legacy configurable directory while preventing the upload
 * writer and Spring resource handler from silently using different roots.
 */
@Component
public final class UploadDirectory {

    private final Path path;

    public UploadDirectory(@Value("${app.upload.dir:uploads}") String configuredDirectory) {
        Path configured = Paths.get(configuredDirectory);
        this.path = (configured.isAbsolute()
                ? configured : Paths.get(System.getProperty("user.dir")).resolve(configured))
                .toAbsolutePath()
                .normalize();
    }

    public Path path() {
        return path;
    }

    public Path createAndResolveRealPath() throws IOException {
        Files.createDirectories(path);
        return path.toRealPath();
    }

    public String resourceLocation() {
        String location = path.toUri().toString();
        return location.endsWith("/") ? location : location + "/";
    }
}
