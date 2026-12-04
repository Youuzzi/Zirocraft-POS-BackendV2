package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.io.CategoryRequest;
import com.zirocraft.billingsoftware.io.CategoryResponse;
import com.zirocraft.billingsoftware.service.CategoryService;
import com.zirocraft.billingsoftware.service.FileUploadService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exercises the legacy media boundary through Spring's real transaction proxy,
 * MySQL 8.4, the configured filesystem directory, and an embedded HTTP server.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class LegacyMediaSpringTransactionHttpIntegrationTest {
    private static final Long STORE_ID = 91001L;
    private static final Path UPLOAD_DIRECTORY = Path.of(
            System.getProperty("java.io.tmpdir"),
            "ziropos-media-integration-" + UUID.randomUUID()
    );
    private static final byte[] PNG_BYTES = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+j6XcAAAAASUVORK5CYII="
    );

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("ziropos_v9")
            .withUsername("test")
            .withPassword("test")
            .withCopyFileToContainer(
                    MountableFile.forHostPath("db/v9/ziropos_v9_schema.sql"),
                    "/docker-entrypoint-initdb.d/01-ziropos_v9_schema.sql"
            );

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("jwt.secret.key", () -> "ZirocraftStudioGokilStandardTestSecretKey2026!@#");
        registry.add("app.upload.dir", () -> UPLOAD_DIRECTORY.toString());
    }

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() throws IOException {
        StoreContext.setScope(STORE_ID);
        Files.createDirectories(UPLOAD_DIRECTORY);
        clearUploadDirectory();
        jdbcTemplate.update("DELETE FROM tbl_category WHERE store_id = ?", STORE_ID);
        jdbcTemplate.update("DELETE FROM tbl_stores WHERE id = ?", STORE_ID);
        jdbcTemplate.update("DELETE FROM tbl_tenants WHERE id = ?", STORE_ID);
        jdbcTemplate.update(
                "INSERT INTO tbl_tenants (id, external_id, name, business_segment, size_tier) VALUES (?, ?, ?, ?, ?)",
                STORE_ID, UUID.randomUUID().toString(), "Media integration tenant", "OTHER", "UMKM"
        );
        jdbcTemplate.update(
                "INSERT INTO tbl_stores (id, external_id, tenant_id, name) VALUES (?, ?, ?, ?)",
                STORE_ID, UUID.randomUUID().toString(), STORE_ID, "Media integration store"
        );
    }

    @AfterEach
    void tearDown() throws IOException {
        StoreContext.clear();
        clearUploadDirectory();
    }

    @Test
    void uploadedImageIsServedOverTheConfiguredHttpRoute() {
        String imageUrl = fileUploadService.uploadFile(imageUpload());

        assertThat(imageUrl).startsWith("/uploads/");
        assertThat(Files.exists(uploadedFile(imageUrl))).isTrue();

        ResponseEntity<byte[]> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1.0" + imageUrl,
                byte[].class
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).containsExactly(PNG_BYTES);
    }

    @Test
    void categoryUploadIsRemovedWhenRealDatabaseInsertRollsBack() throws IOException {
        CategoryRequest invalidRequest = CategoryRequest.builder()
                .name(null)
                .description("Rollback integration test")
                .bgColor("#ffffff")
                .build();

        assertThatThrownBy(() -> categoryService.add(invalidRequest, imageUpload()))
                .isInstanceOf(RuntimeException.class);

        assertThat(uploadedFiles()).isEmpty();
        Integer persistedRows = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tbl_category WHERE store_id = ?",
                Integer.class,
                STORE_ID
        );
        assertThat(persistedRows).isZero();
    }

    @Test
    void categoryImageIsDeletedOnlyAfterDatabaseDeleteCommits() {
        CategoryResponse created = categoryService.add(
                CategoryRequest.builder()
                        .name("Media lifecycle integration")
                        .description("Commit integration test")
                        .bgColor("#ffffff")
                        .build(),
                imageUpload()
        );
        String imageUrl = created.getImgUrl();

        assertThat(Files.exists(uploadedFile(imageUrl))).isTrue();

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            categoryService.delete(created.getCategoryId());
            // The service joined this outer transaction; cleanup must wait for its commit.
            assertThat(Files.exists(uploadedFile(imageUrl))).isTrue();
        });

        assertThat(Files.exists(uploadedFile(imageUrl))).isFalse();
        Long deletedAt = jdbcTemplate.queryForObject(
                "SELECT deleted_at FROM tbl_category WHERE external_id = ? AND store_id = ?",
                Long.class,
                created.getCategoryId(),
                STORE_ID
        );
        assertThat(deletedAt).isNotNull().isPositive();
    }

    private MockMultipartFile imageUpload() {
        return new MockMultipartFile("file", "pixel.png", "image/png", PNG_BYTES);
    }

    private Path uploadedFile(String imageUrl) {
        return UPLOAD_DIRECTORY.resolve(imageUrl.substring("/uploads/".length()));
    }

    private List<Path> uploadedFiles() throws IOException {
        try (Stream<Path> files = Files.list(UPLOAD_DIRECTORY)) {
            return files.toList();
        }
    }

    private void clearUploadDirectory() throws IOException {
        if (Files.notExists(UPLOAD_DIRECTORY)) {
            return;
        }
        try (Stream<Path> files = Files.list(UPLOAD_DIRECTORY)) {
            for (Path file : files.toList()) {
                Files.deleteIfExists(file);
            }
        }
    }
}
