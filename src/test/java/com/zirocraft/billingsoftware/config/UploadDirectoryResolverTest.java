package com.zirocraft.billingsoftware.config;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class UploadDirectoryResolverTest {
    @Test
    void resolvesRelativeDirectoryAgainstWorkingDirectory() {
        Path resolved = UploadDirectoryResolver.resolve("custom-uploads");

        assertThat(resolved)
                .isEqualTo(Path.of(System.getProperty("user.dir"), "custom-uploads")
                        .toAbsolutePath().normalize());
    }

    @Test
    void preservesConfiguredAbsoluteDirectory() {
        Path configured = Path.of(System.getProperty("java.io.tmpdir"), "pos-media-test");

        assertThat(UploadDirectoryResolver.resolve(configured.toString()))
                .isEqualTo(configured.toAbsolutePath().normalize());
    }
}
