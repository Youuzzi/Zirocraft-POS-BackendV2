package com.zirocraft.billingsoftware.config;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves the single filesystem root used by both upload writes and static delivery.
 */
public final class UploadDirectoryResolver {
    private UploadDirectoryResolver() {
    }

    public static Path resolve(String configuredDirectory) {
        Path configured = Paths.get(configuredDirectory);
        return (configured.isAbsolute()
                ? configured : Paths.get(System.getProperty("user.dir")).resolve(configured))
                .toAbsolutePath().normalize();
    }
}
