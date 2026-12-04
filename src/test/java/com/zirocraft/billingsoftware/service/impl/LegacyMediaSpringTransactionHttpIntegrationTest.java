package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.CategoryEntity;
import com.zirocraft.billingsoftware.entity.ItemEntity;
import com.zirocraft.billingsoftware.io.CategoryRequest;
import com.zirocraft.billingsoftware.io.CategoryResponse;
import com.zirocraft.billingsoftware.io.ItemRequest;
import com.zirocraft.billingsoftware.io.ItemResponse;
import com.zirocraft.billingsoftware.service.CategoryService;
import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.service.ItemService;
import com.zirocraft.billingsoftware.repository.CategoryRepository;
import com.zirocraft.billingsoftware.repository.ItemRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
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
import java.math.BigDecimal;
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
    private ItemService itemService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ItemRepository itemRepository;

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
        jdbcTemplate.update("DELETE FROM tbl_items WHERE store_id = ?", STORE_ID);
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
        SecurityContextHolder.clearContext();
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



    @Test
    void itemCreateRollbackRemovesNewUploadWhenDatabaseConstraintRejectsItem() throws IOException {
        CategoryResponse category = createCategory();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("media-operator@example.test", "n/a")
        );
        List<Path> filesBeforeCreate = uploadedFiles();

        assertThat(categoryRepository.findByStoreIdAndExternalIdAndDeletedAt(
                STORE_ID, category.getCategoryId(), 0L
        )).isPresent();

        assertThatThrownBy(() -> itemService.add(
                itemRequest(category.getCategoryId(), BigDecimal.valueOf(-1)),
                imageUpload()
        )).isInstanceOf(RuntimeException.class);

        assertThat(uploadedFiles()).containsExactlyInAnyOrderElementsOf(filesBeforeCreate);
        Integer persistedItems = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tbl_items WHERE store_id = ?",
                Integer.class,
                STORE_ID
        );
        assertThat(persistedItems).isZero();
    }

    @Test
    void itemReplacementRollbackPreservesOldImageAndRemovesNewUpload() throws IOException {
        CategoryResponse category = createCategory();
        String oldImageUrl = fileUploadService.uploadFile(imageUpload());
        ItemEntity item = persistItem(category.getCategoryId(), oldImageUrl);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("media-operator@example.test", "n/a")
        );
        List<Path> filesBeforeReplacement = uploadedFiles();

        assertThatThrownBy(() -> itemService.update(
                item.getExternalId(),
                itemRequest(category.getCategoryId(), BigDecimal.valueOf(-1)),
                imageUpload()
        )).isInstanceOf(RuntimeException.class);

        assertThat(uploadedFiles()).containsExactlyInAnyOrderElementsOf(filesBeforeReplacement);
        ItemEntity persisted = itemRepository.findByStoreIdAndExternalIdAndDeletedAt(
                STORE_ID, item.getExternalId(), 0L
        ).orElseThrow();
        assertThat(persisted.getImgUrl()).isEqualTo(oldImageUrl);
        assertThat(Files.exists(uploadedFile(oldImageUrl))).isTrue();
    }

    @Test
    void itemReplacementDeletesOldImageOnlyAfterOuterDatabaseCommit() {
        CategoryResponse category = createCategory();
        String oldImageUrl = fileUploadService.uploadFile(imageUpload());
        ItemEntity item = persistItem(category.getCategoryId(), oldImageUrl);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("media-operator@example.test", "n/a")
        );
        String[] replacementImageUrl = new String[1];

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            ItemResponse updated = itemService.update(
                    item.getExternalId(),
                    itemRequest(category.getCategoryId(), BigDecimal.valueOf(1500)),
                    imageUpload()
            );
            replacementImageUrl[0] = updated.getImageUrl();

            assertThat(Files.exists(uploadedFile(oldImageUrl))).isTrue();
            assertThat(Files.exists(uploadedFile(replacementImageUrl[0]))).isTrue();
        });

        assertThat(Files.exists(uploadedFile(oldImageUrl))).isFalse();
        assertThat(Files.exists(uploadedFile(replacementImageUrl[0]))).isTrue();
        ItemEntity persisted = itemRepository.findByStoreIdAndExternalIdAndDeletedAt(
                STORE_ID, item.getExternalId(), 0L
        ).orElseThrow();
        assertThat(persisted.getImgUrl()).isEqualTo(replacementImageUrl[0]);
    }

    private CategoryResponse createCategory() {
        return categoryService.add(
                CategoryRequest.builder()
                        .name("Item media integration")
                        .description("Item transaction integration test")
                        .bgColor("#ffffff")
                        .build(),
                imageUpload()
        );
    }

    private ItemEntity persistItem(String categoryId, String imageUrl) {
        return new TransactionTemplate(transactionManager).execute(status -> {
            CategoryEntity category = categoryRepository
                    .findByStoreIdAndExternalIdAndDeletedAt(STORE_ID, categoryId, 0L)
                    .orElseThrow();
            return itemRepository.saveAndFlush(ItemEntity.builder()
                    .storeId(STORE_ID)
                    .category(category)
                    .name("Original integration item")
                    .sku("MEDIA-001")
                    .price(BigDecimal.valueOf(1000))
                    .stock(BigDecimal.TEN)
                    .imgUrl(imageUrl)
                    .build());
        });
    }

    private ItemRequest itemRequest(String categoryId, BigDecimal price) {
        return ItemRequest.builder()
                .name("Updated integration item")
                .sku("MEDIA-001")
                .price(price)
                .categoryId(categoryId)
                .description("Updated during media integration test")
                .stock(10)
                .build();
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
