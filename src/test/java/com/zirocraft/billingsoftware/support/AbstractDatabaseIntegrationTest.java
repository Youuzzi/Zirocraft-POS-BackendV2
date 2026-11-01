package com.zirocraft.billingsoftware.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.MountableFile;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Basis test integrasi: MySQL 8.4 nyata via Testcontainers, skema dari db/v9/ziropos_v9_schema.sql.
 *
 * Satu container dipakai untuk seluruh JVM. Container dinyalakan sekali dan tidak dihentikan
 * manual; Testcontainers (Ryuk) membersihkannya saat JVM selesai. Dengan begitu konteks Spring
 * yang di-cache selalu punya koneksi yang hidup.
 */
public abstract class AbstractDatabaseIntegrationTest {

    protected static final String PASSWORD = "Password123!";
    protected static final ObjectMapper JSON = new ObjectMapper();

    // Secret acak dinamis per JVM agar tidak hardcode di repo
    private static final String TEST_JWT_SECRET =
            UUID.randomUUID().toString() + UUID.randomUUID().toString();

    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_v9")
                    .withUsername("test")
                    .withPassword("test")
                    .withCopyFileToContainer(
                            MountableFile.forHostPath("db/v9/ziropos_v9_schema.sql"),
                            "/docker-entrypoint-initdb.d/01-ziropos_v9_schema.sql"
                    );

    static {
        MYSQL.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");

        // Menggunakan secret acak dinamis per JVM
        registry.add("jwt.secret.key", () -> TEST_JWT_SECRET);

        // Rate limit akan memblokir test yang login berkali-kali dari IP yang sama.
        registry.add("ziropos.ratelimit.enabled", () -> "false");
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    /** Session hasil login ke satu toko. */
    protected record Session(String access, String refresh, Long storeId) {
    }

    @BeforeEach
    void cleanDatabase() {
        // Urutan menghormati foreign key.
        jdbc.update("DELETE FROM tbl_auth_refresh_tokens");
        jdbc.update("DELETE FROM tbl_auth_sessions");
        jdbc.update("DELETE FROM tbl_audit_logs");
        jdbc.update("DELETE FROM tbl_expenses");
        jdbc.update("DELETE FROM tbl_order_items");
        jdbc.update("DELETE FROM tbl_orders");
        jdbc.update("DELETE FROM tbl_stock_ledger");
        jdbc.update("DELETE FROM tbl_recipes");
        jdbc.update("DELETE FROM tbl_shifts");
        jdbc.update("DELETE FROM tbl_order_counters");
        jdbc.update("DELETE FROM tbl_settings");
        jdbc.update("DELETE FROM tbl_items");
        jdbc.update("DELETE FROM tbl_category");
        jdbc.update("DELETE FROM tbl_store_memberships");
        jdbc.update("DELETE FROM tbl_stores");
        jdbc.update("DELETE FROM tbl_users");
        jdbc.update("DELETE FROM tbl_tenants");
    }

    // ---------------------------------------------------------------- fixture

    protected Long insertTenant() {
        String externalId = UUID.randomUUID().toString();
        jdbc.update(
                "INSERT INTO tbl_tenants (external_id, name, business_segment, size_tier, created_at) "
                        + "VALUES (?, ?, 'CAFE', 'UMKM', ?)",
                externalId, "Tenant Test", System.currentTimeMillis()
        );
        return jdbc.queryForObject("SELECT id FROM tbl_tenants WHERE external_id = ?", Long.class, externalId);
    }

    protected Long insertStore(Long tenantId, String name) {
        String externalId = UUID.randomUUID().toString();
        jdbc.update(
                "INSERT INTO tbl_stores (external_id, tenant_id, name, created_at) VALUES (?, ?, ?, ?)",
                externalId, tenantId, name, System.currentTimeMillis()
        );
        return jdbc.queryForObject("SELECT id FROM tbl_stores WHERE external_id = ?", Long.class, externalId);
    }

    protected Long insertUser(String email, String rawPassword, String status) {
        jdbc.update(
                "INSERT INTO tbl_users (external_id, email, password_hash, full_name, status, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), email.toLowerCase(), passwordEncoder.encode(rawPassword),
                "Test User", status, System.currentTimeMillis()
        );
        return jdbc.queryForObject("SELECT id FROM tbl_users WHERE email = ?", Long.class, email.toLowerCase());
    }

    protected void insertMembership(Long storeId, Long userId, String role, String status) {
        jdbc.update(
                "INSERT INTO tbl_store_memberships (external_id, store_id, user_id, role, status, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), storeId, userId, role, status, System.currentTimeMillis()
        );
    }

    protected void setMembershipStatus(Long userId, Long storeId, String status) {
        jdbc.update("UPDATE tbl_store_memberships SET status = ? WHERE store_id = ? AND user_id = ?",
                status, storeId, userId);
    }

    protected void softDeleteStore(Long storeId) {
        jdbc.update("UPDATE tbl_stores SET deleted_at = ? WHERE id = ?", System.currentTimeMillis(), storeId);
    }

    protected Long insertCategory(Long storeId, String name) {
        String externalId = UUID.randomUUID().toString();
        jdbc.update(
                "INSERT INTO tbl_category (external_id, store_id, name, deleted_at, created_at) "
                        + "VALUES (?, ?, ?, 0, ?)",
                externalId, storeId, name, System.currentTimeMillis()
        );
        return jdbc.queryForObject("SELECT id FROM tbl_category WHERE external_id = ?", Long.class, externalId);
    }

    protected Long insertItem(Long storeId, Long categoryId, String name) {
        String externalId = UUID.randomUUID().toString();
        jdbc.update(
                "INSERT INTO tbl_items (external_id, store_id, category_id, name, price, stock, version, deleted_at, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 0, 0, ?)",
                externalId, storeId, categoryId, name, new BigDecimal("15000"), new BigDecimal("10"),
                System.currentTimeMillis()
        );
        return jdbc.queryForObject("SELECT id FROM tbl_items WHERE external_id = ?", Long.class, externalId);
    }

    // ---------------------------------------------------------------- http

    /** servletPath diset manual karena TenantFilter membacanya; MockMvc tidak mengisinya otomatis. */
    protected MvcResult postJson(String path, Object body) throws Exception {
        MockHttpServletRequestBuilder request = post(path)
                .servletPath(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body));
        return mvc.perform(request).andReturn();
    }

    protected MvcResult getWithBearer(String path, String token) throws Exception {
        MockHttpServletRequestBuilder request = get(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token);
        return mvc.perform(request).andReturn();
    }

    protected int status(MvcResult result) {
        return result.getResponse().getStatus();
    }

    protected JsonNode json(MvcResult result) throws Exception {
        return JSON.readTree(result.getResponse().getContentAsString());
    }

    /** Login dua langkah sampai mendapat token untuk satu toko. */
    protected Session loginToStore(String email, Long storeId) throws Exception {
        MvcResult login = postJson("/login", Map.of("email", email, "password", PASSWORD));
        if (status(login) != 200) {
            throw new AssertionError("login gagal dengan status " + status(login));
        }
        String selectionToken = json(login).get("selectionToken").asText();

        MvcResult select = postJson("/login/select-store",
                Map.of("selectionToken", selectionToken, "storeId", storeId));
        if (status(select) != 200) {
            throw new AssertionError("select-store gagal dengan status " + status(select));
        }

        JsonNode body = json(select);
        return new Session(body.get("token").asText(), body.get("refreshToken").asText(), storeId);
    }

    protected MvcResult refresh(String refreshToken) throws Exception {
        return postJson("/refresh", Map.of("refreshToken", refreshToken));
    }
}