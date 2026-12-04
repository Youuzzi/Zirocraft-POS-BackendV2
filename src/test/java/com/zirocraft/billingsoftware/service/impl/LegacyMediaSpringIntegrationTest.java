package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.config.WebConfig;
import com.zirocraft.billingsoftware.entity.CategoryEntity;
import com.zirocraft.billingsoftware.io.CategoryRequest;
import com.zirocraft.billingsoftware.repository.CategoryRepository;
import com.zirocraft.billingsoftware.repository.ItemRepository;
import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.service.CategoryService;
import com.zirocraft.billingsoftware.util.SanitizerUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the legacy media lifecycle through Spring's transaction proxy,
 * an actual H2 transaction, the filesystem upload adapter, and MVC static delivery.
 * It deliberately does not load the legacy application's full security/JPA graph.
 */
@SpringJUnitConfig(classes = LegacyMediaSpringIntegrationTest.TestConfiguration.class)
@WebAppConfiguration
@TestPropertySource(properties = "app.upload.dir=target/pos-media-spring-integration")
class LegacyMediaSpringIntegrationTest {
    private static final Long STORE_ID = 741L;
    private static final byte[] GIF = java.util.Base64.getDecoder().decode(
            "R0lGODlhAQABAAD/ACwAAAAAAQABAAACADs=");

    @Autowired private CategoryService categoryService;
    @Autowired private CategoryRepository categories;
    @Autowired private ItemRepository items;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private FileUploadService uploads;
    @Autowired private WebApplicationContext webApplicationContext;
    @Value("${app.upload.dir}") private String uploadDirectory;

    private MockMvc mockMvc;
    private Path uploadRoot;

    @BeforeEach
    void setUp() throws IOException {
        StoreContext.setScope(STORE_ID);
        uploadRoot = Path.of(uploadDirectory).toAbsolutePath().normalize();
        deleteUploadRoot();
        Files.createDirectories(uploadRoot);
        jdbc.execute("DROP TABLE IF EXISTS media_tx_probe");
        jdbc.execute("CREATE TABLE media_tx_probe (id INTEGER PRIMARY KEY)");
        reset(categories, items);
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @AfterEach
    void tearDown() throws IOException {
        StoreContext.clear();
        deleteUploadRoot();
    }

    @Test
    void realSpringRollbackRollsBackDatabaseWriteAndDeletesUploadedFile() {
        when(categories.save(any(CategoryEntity.class))).thenAnswer(invocation -> {
            jdbc.update("INSERT INTO media_tx_probe(id) VALUES (1)");
            throw new IllegalStateException("simulated persistence failure");
        });

        assertThatThrownBy(() -> categoryService.add(categoryRequest(), upload()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("simulated persistence failure");

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM media_tx_probe", Integer.class)).isZero();
        try (var files = Files.list(uploadRoot)) {
            assertThat(files).isEmpty();
        } catch (IOException exception) {
            throw new AssertionError("Could not inspect upload directory", exception);
        }
    }

    @Test
    void successfulSpringCommitKeepsUploadedFileAndDatabaseWrite() {
        when(categories.save(any(CategoryEntity.class))).thenAnswer(invocation -> {
            CategoryEntity category = invocation.getArgument(0);
            category.setExternalId(UUID.randomUUID().toString());
            category.setCreatedAt(System.currentTimeMillis());
            jdbc.update("INSERT INTO media_tx_probe(id) VALUES (1)");
            return category;
        });

        var response = categoryService.add(categoryRequest(), upload());

        assertThat(response.getImgUrl()).startsWith("/uploads/");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM media_tx_probe", Integer.class)).isEqualTo(1);
        assertThat(uploadRoot.resolve(response.getImgUrl().substring("/uploads/".length()))).isRegularFile();
    }

    @Test
    void configuredStaticResourceHandlerServesTheFileWrittenToTheSameDirectory() throws Exception {
        Path servedFile = uploadRoot.resolve("http-visible.gif");
        Files.write(servedFile, GIF);

        mockMvc.perform(get("/uploads/http-visible.gif"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(GIF));
    }

    private CategoryRequest categoryRequest() {
        return CategoryRequest.builder()
                .name("Integration category")
                .description("Media transaction test")
                .bgColor("#ffffff")
                .build();
    }

    private MockMultipartFile upload() {
        return new MockMultipartFile("file", "pixel.gif", "image/gif", GIF);
    }

    private void deleteUploadRoot() throws IOException {
        if (uploadRoot == null || Files.notExists(uploadRoot)) return;
        try (var paths = Files.walk(uploadRoot)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }

    @Configuration
    @EnableTransactionManagement
    @EnableWebMvc
    @Import(WebConfig.class)
    static class TestConfiguration {
        @Bean
        DataSource dataSource() {
            return new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.H2)
                    .generateUniqueName(true)
                    .build();
        }

        @Bean
        PlatformTransactionManager transactionManager(DataSource dataSource) {
            return new DataSourceTransactionManager(dataSource);
        }

        @Bean
        JdbcTemplate jdbcTemplate(DataSource dataSource) {
            return new JdbcTemplate(dataSource);
        }

        @Bean
        CategoryRepository categoryRepository() {
            return mock(CategoryRepository.class);
        }

        @Bean
        ItemRepository itemRepository() {
            return mock(ItemRepository.class);
        }

        @Bean
        SanitizerUtil sanitizerUtil() {
            SanitizerUtil sanitizer = mock(SanitizerUtil.class);
            when(sanitizer.cleanTextOnly(any())).thenAnswer(invocation -> invocation.getArgument(0));
            return sanitizer;
        }

        @Bean
        FileUploadService fileUploadService(@Value("${app.upload.dir:uploads}") String directory) {
            return new FileUploadServiceImpl(directory);
        }

        @Bean
        CategoryServiceImpl categoryService(
                CategoryRepository categories,
                FileUploadService uploads,
                ItemRepository items,
                SanitizerUtil sanitizer) {
            return new CategoryServiceImpl(categories, uploads, items, sanitizer);
        }
    }
}
