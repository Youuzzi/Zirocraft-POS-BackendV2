package com.zirocraft.billingsoftware.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class WebConfigTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void servesFromTheSameConfiguredDirectoryUsedByTheUploadWriter() {
        UploadDirectory uploadDirectory = new UploadDirectory(temporaryDirectory.toString());
        WebConfig webConfig = new WebConfig(uploadDirectory);

        assertThat(URI.create(webConfig.uploadResourceLocation()).getScheme()).isEqualTo("file");
        assertThat(Path.of(URI.create(webConfig.uploadResourceLocation())))
                .isEqualTo(uploadDirectory.path());
    }

    @Test
    void resolvesRelativeUploadDirectoriesAgainstTheApplicationWorkingDirectory() {
        UploadDirectory uploadDirectory = new UploadDirectory("custom-uploads");

        assertThat(uploadDirectory.path())
                .isEqualTo(Path.of(System.getProperty("user.dir"), "custom-uploads")
                        .toAbsolutePath()
                        .normalize());
        assertThat(uploadDirectory.resourceLocation()).endsWith("/");
    }
}
