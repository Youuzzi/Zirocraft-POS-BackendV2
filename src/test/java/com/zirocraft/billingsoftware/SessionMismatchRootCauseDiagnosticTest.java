package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.StoreEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import jakarta.persistence.EntityManager;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SessionMismatchRootCauseDiagnosticTest
 *
 * OBJECTIVE:
 * Capture Hibernate Session state at the exact moment UserRepository.findByDeletedAt()
 * query is executed (during TenantFilter-scoped request).
 *
 * APPROACH:
 * Use Hibernate StatementInspector (Hibernate 6.x) to intercept SQL statement
 * before execution. At that moment, capture Session state and filter state.
 *
 * EVIDENCE CAPTURED:
 * - Session identity at query time
 * - Whether tenantFilter is enabled at query time
 * - Whether deletedFilter is enabled at query time
 * - StoreContext value at query time
 * - SQL statement text (to check for WHERE store_id=?)
 *
 * CONSTRAINT:
 * Cannot modify production code, UserRepository, TenantFilter, StoreContext.
 * Only observe state during request processing.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class SessionMismatchRootCauseDiagnosticTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_rootcause_diag")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.show-sql", () -> "true");
        registry.add("logging.level.org.hibernate.SQL", () -> "DEBUG");
        registry.add("jwt.secret.key", () -> "ZirocraftStudioGokilStandardTestSecretKey2026!@#");
    }

    // ========================================================================
    // STATEMENT INSPECTOR - Captures query-time session state
    // ========================================================================

    /**
     * Hibernate 6.x StatementInspector that intercepts SQL statements
     * before execution and captures Session state at that moment.
     *
     * This is called by Hibernate BEFORE executing any SQL statement,
     * allowing us to capture the exact Session state at query time.
     */
    public static class QueryTimeSessionCaptureInspector implements StatementInspector {

        private static final ThreadLocal<QueryCapture> capture = new ThreadLocal<>();

        @Autowired(required = false)
        private EntityManager entityManager;

        /**
         * Called by Hibernate before executing SQL statement.
         * This is where we capture Session state.
         */
        @Override
        public String inspect(String sql) {
            // Only capture for tbl_users queries (repository queries)
            if (sql.contains("tbl_users") && sql.toUpperCase().contains("SELECT")) {
                try {
                    QueryCapture c = new QueryCapture();
                    c.timestamp = System.currentTimeMillis();
                    c.threadId = Thread.currentThread().getId();
                    c.sqlStatement = sql;

                    if (entityManager != null) {
                        try {
                            Session session = entityManager.unwrap(Session.class);
                            c.sessionIdentity = System.identityHashCode(session);
                            c.entityManagerIdentity = System.identityHashCode(entityManager);

                            // Capture filter state
                            Filter tenantFilter = session.getEnabledFilter("tenantFilter");
                            Filter deletedFilter = session.getEnabledFilter("deletedFilter");

                            c.tenantFilterEnabled = (tenantFilter != null);
                            c.deletedFilterEnabled = (deletedFilter != null);

                            c.captureSuccessful = true;
                        } catch (Exception e) {
                            c.captureException = e.getClass().getSimpleName() + ": " + e.getMessage();
                        }

                        // Capture StoreContext
                        try {
                            c.storeContextValue = StoreContext.getStoreId();
                        } catch (Exception e) {
                            c.storeContextException = e.getClass().getSimpleName();
                        }
                    }

                    capture.set(c);
                } catch (Exception e) {
                    // Silently fail capture, don't interrupt query
                }
            }

            // Return SQL unchanged (no modification)
            return sql;
        }

        public static QueryCapture getCapture() {
            return capture.get();
        }

        public static void clearCapture() {
            capture.remove();
        }
    }

    /**
     * Configuration to register StatementInspector as Hibernate component
     */
    @Configuration
    public static class DiagnosticConfiguration {

        @Bean
        public StatementInspector statementInspector(EntityManager entityManager) {
            QueryTimeSessionCaptureInspector inspector = new QueryTimeSessionCaptureInspector();
            inspector.entityManager = entityManager;
            return inspector;
        }
    }

    /**
     * Data container for captured query-time state
     */
    public static class QueryCapture {
        public long timestamp;
        public long threadId;
        public Integer sessionIdentity;
        public Integer entityManagerIdentity;
        public Boolean tenantFilterEnabled;
        public Boolean deletedFilterEnabled;
        public Long storeContextValue;
        public String sqlStatement;
        public boolean captureSuccessful;
        public String captureException;
        public String storeContextException;
    }

    // ========================================================================
    // TEST REPOSITORIES
    // ========================================================================

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setupDiagnostic() {
        QueryTimeSessionCaptureInspector.clearCapture();
    }

    // ========================================================================
    // DIAGNOSTIC TEST
    // ========================================================================

    @Test
    void diagnoseQueryTimeSessionAndFilterState() throws Exception {

        System.out.println();
        System.out.println("============================================================");
        System.out.println("SESSION / TENANT FILTER ROOT CAUSE DIAGNOSTIC");
        System.out.println("============================================================");

        // ====================================================================
        // STEP 1 — CREATE REAL STORES
        // ====================================================================

        StoreEntity storeOne = StoreEntity.builder()
                .tenantId("TENANT-DIAG-1")
                .externalId("DIAG-ROOT-STORE-1")
                .name("Diagnostic Store One")
                .address("Diagnostic Address One")
                .phone("080000000001")
                .build();

        StoreEntity storeTwo = StoreEntity.builder()
                .tenantId("TENANT-DIAG-2")
                .externalId("DIAG-ROOT-STORE-2")
                .name("Diagnostic Store Two")
                .address("Diagnostic Address Two")
                .phone("080000000002")
                .build();

        storeOne = storeRepository.saveAndFlush(storeOne);
        storeTwo = storeRepository.saveAndFlush(storeTwo);

        assertNotNull(storeOne.getId(), "Store 1 ID must be generated");
        assertNotNull(storeTwo.getId(), "Store 2 ID must be generated");

        System.out.println();
        System.out.println("[STEP 1] Create Real Stores");
        System.out.println("-".repeat(60));
        System.out.println("Store 1 ID = " + storeOne.getId());
        System.out.println("Store 2 ID = " + storeTwo.getId());

        // ====================================================================
        // STEP 2 — CREATE USERS IN DIFFERENT STORES
        // ====================================================================

        UserEntity storeOneUser = UserEntity.builder()
                .storeId(storeOne.getId())
                .externalId("DIAG-ROOT-USER-1")
                .name("Diagnostic Store One User")
                .email("diag.store1@test.local")
                .phone("0811111111")
                .password("hashed-password")
                .pin("111111")
                .role("ROLE_CASHIER")
                .build();

        UserEntity storeTwoOwner = UserEntity.builder()
                .storeId(storeTwo.getId())
                .externalId("DIAG-ROOT-USER-2")
                .name("Diagnostic Store Two Owner")
                .email("diag.store2@test.local")
                .phone("0822222222")
                .password("hashed-password")
                .pin("222222")
                .role("ROLE_OWNER")
                .build();

        userRepository.saveAndFlush(storeOneUser);
        userRepository.saveAndFlush(storeTwoOwner);

        System.out.println();
        System.out.println("[STEP 2] Create Users");
        System.out.println("-".repeat(60));
        System.out.println("Store 1 user = " + storeOneUser.getEmail() + " (storeId=" + storeOneUser.getStoreId() + ")");
        System.out.println("Store 2 user = " + storeTwoOwner.getEmail() + " (storeId=" + storeTwoOwner.getStoreId() + ")");

        // ====================================================================
        // STEP 3 — GENERATE JWT FOR STORE 2
        // ====================================================================

        UserDetails ownerDetails = org.springframework.security.core.userdetails.User
                .withUsername(storeTwoOwner.getEmail())
                .password(storeTwoOwner.getPassword())
                .authorities("ROLE_OWNER")
                .build();

        String token = jwtUtil.generateToken(ownerDetails, storeTwo.getId());

        System.out.println();
        System.out.println("[STEP 3] Generate JWT");
        System.out.println("-".repeat(60));
        System.out.println("JWT storeId = " + storeTwo.getId());

        // ====================================================================
        // STEP 4 — EXECUTE GET /admin/users REQUEST
        // ====================================================================

        System.out.println();
        System.out.println("[STEP 4] Execute GET /admin/users");
        System.out.println("-".repeat(60));

        mockMvc.perform(
                        get("/admin/users")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk());

        System.out.println("HTTP 200 OK received");

        // ====================================================================
        // STEP 5 — VERIFY CAPTURE WAS TRIGGERED
        // ====================================================================

        QueryCapture capture = QueryTimeSessionCaptureInspector.getCapture();

        System.out.println();
        System.out.println("[STEP 5] Verify Query-Time Capture");
        System.out.println("-".repeat(60));

        if (capture == null) {
            System.out.println("❌ CAPTURE FAILED: StatementInspector did not capture query");
            System.out.println("   Possible reasons:");
            System.out.println("   - Repository query was not executed");
            System.out.println("   - StatementInspector not registered");
            System.out.println("   - SQL pattern not matched");
            throw new AssertionError("Query capture is NULL - StatementInspector did not work");
        }

        if (!capture.captureSuccessful) {
            System.out.println("❌ CAPTURE PARTIALLY FAILED");
            System.out.println("   Exception: " + capture.captureException);
            throw new AssertionError("Query capture failed: " + capture.captureException);
        }

        System.out.println("✓ CAPTURE SUCCESSFUL");
        System.out.println("  StatementInspector intercepted and captured query-time state");

        // ====================================================================
        // STEP 6 — DISPLAY QUERY-TIME SESSION STATE
        // ====================================================================

        System.out.println();
        System.out.println("[STEP 6] QUERY-TIME SESSION STATE");
        System.out.println("-".repeat(60));

        System.out.println("SQL Statement        : " + capture.sqlStatement.substring(0, Math.min(80, capture.sqlStatement.length())) + "...");
        System.out.println("Thread ID            : " + capture.threadId);
        System.out.println("Timestamp            : " + capture.timestamp);
        System.out.println("EntityManager identity : " + String.format("0x%08X", capture.entityManagerIdentity));
        System.out.println("Session identity     : " + String.format("0x%08X", capture.sessionIdentity));
        System.out.println("tenantFilter enabled : " + capture.tenantFilterEnabled);
        System.out.println("deletedFilter enabled: " + capture.deletedFilterEnabled);
        System.out.println("StoreContext value   : " + capture.storeContextValue);

        if (capture.storeContextException != null) {
            System.out.println("StoreContext error   : " + capture.storeContextException);
        }

        // ====================================================================
        // STEP 7 — INTERPRETATION
        // ====================================================================

        System.out.println();
        System.out.println("[STEP 7] INTERPRETATION");
        System.out.println("-".repeat(60));

        if (Boolean.TRUE.equals(capture.tenantFilterEnabled)) {
            System.out.println("✓ VERIFIED: tenantFilter IS ENABLED at query time");
            System.out.println();
            System.out.println("Status of hypothesis:");
            System.out.println("  'Filter is lost before repository query' → NOT PROVEN");
            System.out.println();
            System.out.println("Next: Check SQL log above for WHERE store_id=? clause");
            System.out.println("  If present → filter working correctly");
            System.out.println("  If missing → filter enabled but not applied (different problem)");
        } else {
            System.out.println("✗ VERIFIED: tenantFilter NOT ENABLED at query time");
            System.out.println();
            System.out.println("Status of hypothesis:");
            System.out.println("  'Filter is lost before repository query' → LIKELY CONFIRMED");
            System.out.println();
            System.out.println("Next investigation:");
            System.out.println("  1. Check if OpenEntityManagerInViewInterceptor opened new Session");
            System.out.println("  2. Verify Session lifecycle between TenantFilter and Repository");
        }

        System.out.println();
        System.out.println("============================================================");
        System.out.println("DIAGNOSTIC COMPLETE");
        System.out.println("============================================================");
        System.out.println();
    }
}