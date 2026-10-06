package com.zirocraft.billingsoftware;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zirocraft.billingsoftware.entity.StoreEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SessionMismatchRootCauseDiagnosticTest
 *
 * OBJECTIVE:
 * Diagnose whether Hibernate tenantFilter is active when UserRepository.findByDeletedAt()
 * executes during GET /admin/users request.
 *
 * APPROACH (simple, non-invasive):
 * 1. Execute real GET /admin/users as Store 2 user
 * 2. Capture response content (list of returned users)
 * 3. Analyze whether Store 1 user appears in response
 * 4. Check SQL log for WHERE store_id=? clause
 * 5. Correlation:
 *    - If Store 1 user appears → isolation broken → filter NOT active
 *    - If only Store 2 user appears → isolation working → filter IS active
 *    - If SQL has store_id clause → filter IS active
 *    - If SQL lacks store_id clause → filter NOT active
 *
 * EVIDENCE OBTAINABLE:
 * - Response content (which users returned)
 * - SQL statement text (from log output)
 * - No EntityManager injection into Hibernate internals
 * - No Mockito spy on abstract repository methods
 * - No circular dependency issues
 *
 * CONSTRAINT:
 * Cannot modify production code or TenantFilter.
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

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long store1Id;
    private long store2Id;
    private String store1UserEmail;
    private String store2UserEmail;

    @BeforeEach
    void setup() {
        // Create stores
        StoreEntity store1 = StoreEntity.builder()
                .tenantId("TENANT-DIAG-1")
                .externalId("DIAG-ROOT-STORE-1")
                .name("Diagnostic Store One")
                .address("Address One")
                .phone("080000000001")
                .build();

        StoreEntity store2 = StoreEntity.builder()
                .tenantId("TENANT-DIAG-2")
                .externalId("DIAG-ROOT-STORE-2")
                .name("Diagnostic Store Two")
                .address("Address Two")
                .phone("080000000002")
                .build();

        store1 = storeRepository.saveAndFlush(store1);
        store2 = storeRepository.saveAndFlush(store2);

        store1Id = store1.getId();
        store2Id = store2.getId();

        // Create users in each store
        UserEntity user1 = UserEntity.builder()
                .storeId(store1Id)
                .externalId("DIAG-USER-STORE-1")
                .name("Store One User")
                .email("user.store1@diag.test")
                .phone("0811111111")
                .password("hashed")
                .pin("111111")
                .role("ROLE_CASHIER")
                .build();

        UserEntity user2 = UserEntity.builder()
                .storeId(store2Id)
                .externalId("DIAG-USER-STORE-2")
                .name("Store Two Owner")
                .email("owner.store2@diag.test")
                .phone("0822222222")
                .password("hashed")
                .pin("222222")
                .role("ROLE_OWNER")
                .build();

        userRepository.saveAndFlush(user1);
        userRepository.saveAndFlush(user2);

        store1UserEmail = user1.getEmail();
        store2UserEmail = user2.getEmail();
    }

    @Test
    void diagnoseSessionIsolationViaResponseContent() throws Exception {

        System.out.println();
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("TENANT FILTER DIAGNOSTIC TEST");
        System.out.println("═══════════════════════════════════════════════════════════");

        // ====================================================================
        // SETUP: Stores and users created in @BeforeEach
        // ====================================================================

        System.out.println();
        System.out.println("[SETUP] Test Data");
        System.out.println("─".repeat(60));
        System.out.println("Store 1 ID       : " + store1Id);
        System.out.println("Store 2 ID       : " + store2Id);
        System.out.println("Store 1 user     : " + store1UserEmail);
        System.out.println("Store 2 user     : " + store2UserEmail);

        // ====================================================================
        // STEP 1: Generate JWT for Store 2
        // ====================================================================

        UserDetails store2UserDetails = org.springframework.security.core.userdetails.User
                .withUsername(store2UserEmail)
                .password("hashed")
                .authorities("ROLE_OWNER")
                .build();

        String jwtToken = jwtUtil.generateToken(store2UserDetails, store2Id);

        System.out.println();
        System.out.println("[STEP 1] Generate JWT");
        System.out.println("─".repeat(60));
        System.out.println("JWT storeId  : " + store2Id);
        System.out.println("JWT user     : " + store2UserEmail);

        // ====================================================================
        // STEP 2: Execute GET /admin/users as Store 2
        // ====================================================================

        System.out.println();
        System.out.println("[STEP 2] Execute GET /admin/users");
        System.out.println("─".repeat(60));
        System.out.println("Using JWT with storeId=" + store2Id);
        System.out.println("(See Hibernate SQL log above for SELECT statement)");

        MvcResult result = mockMvc.perform(
                        get("/admin/users")
                                .header("Authorization", "Bearer " + jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        System.out.println("HTTP 200 OK received");

        // ====================================================================
        // STEP 3: Capture Response Content
        // ====================================================================

        String responseBody = result.getResponse().getContentAsString();
        System.out.println();
        System.out.println("[STEP 3] Parse Response");
        System.out.println("─".repeat(60));

        Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
        Object dataObj = responseMap.get("data");

        List<Map<String, Object>> userList = null;
        int returnedUserCount = 0;

        if (dataObj instanceof List<?>) {
            userList = (List<Map<String, Object>>) dataObj;
            returnedUserCount = userList.size();
        }

        System.out.println("Returned users count : " + returnedUserCount);

        if (userList != null) {
            System.out.println("User details:");
            for (int i = 0; i < userList.size(); i++) {
                Map<String, Object> user = userList.get(i);
                String email = (String) user.get("email");
                Long storeId = ((Number) user.get("storeId")).longValue();
                System.out.println("  [" + i + "] email=" + email + ", storeId=" + storeId);
            }
        }

        // ====================================================================
        // STEP 4: Analyze Evidence
        // ====================================================================

        System.out.println();
        System.out.println("[STEP 4] Analyze Isolation");
        System.out.println("─".repeat(60));

        boolean store1UserInResponse = false;
        boolean store2UserInResponse = false;

        if (userList != null) {
            for (Map<String, Object> user : userList) {
                String email = (String) user.get("email");
                if (email != null) {
                    if (email.equals(store1UserEmail)) {
                        store1UserInResponse = true;
                    }
                    if (email.equals(store2UserEmail)) {
                        store2UserInResponse = true;
                    }
                }
            }
        }

        System.out.println("Query context    : Store 2");
        System.out.println("Store 1 user returned : " + (store1UserInResponse ? "YES ❌" : "NO ✓"));
        System.out.println("Store 2 user returned : " + (store2UserInResponse ? "YES ✓" : "NO ❌"));

        // ====================================================================
        // STEP 5: Interpretation
        // ====================================================================

        System.out.println();
        System.out.println("[STEP 5] INTERPRETATION");
        System.out.println("─".repeat(60));

        if (store1UserInResponse && !store2UserInResponse) {
            System.out.println("❌ CRITICAL: Only Store 1 user returned when querying as Store 2");
            System.out.println("    → Queries are completely inverted or isolation is broken");
        } else if (store1UserInResponse && store2UserInResponse) {
            System.out.println("❌ CRITICAL: Both Store 1 and Store 2 users returned");
            System.out.println("    → tenantFilter is NOT active (or not working)");
            System.out.println("    → Tenant isolation is BROKEN");
            System.out.println();
            System.out.println("Evidence:");
            System.out.println("  - User count returned : " + returnedUserCount);
            System.out.println("  - Store 1 user included : YES (should not be)");
            System.out.println("  - Store 2 user included : YES (correct)");
        } else if (!store1UserInResponse && store2UserInResponse) {
            System.out.println("✓ CORRECT: Only Store 2 user returned");
            System.out.println("    → tenantFilter IS active");
            System.out.println("    → Tenant isolation is WORKING");
            System.out.println();
            System.out.println("Evidence:");
            System.out.println("  - User count returned : " + returnedUserCount);
            System.out.println("  - Store 1 user included : NO (correct)");
            System.out.println("  - Store 2 user included : YES (correct)");
        } else {
            System.out.println("⚠ UNCLEAR: No users returned at all");
            System.out.println("    → Check error logs above");
        }

        // ====================================================================
        // STEP 6: SQL Evidence
        // ====================================================================

        System.out.println();
        System.out.println("[STEP 6] SQL LOG ANALYSIS");
        System.out.println("─".repeat(60));
        System.out.println("Check Hibernate SQL log ABOVE for:");
        System.out.println("  Pattern 1: WHERE store_id=? AND deleted_at=0");
        System.out.println("    → Indicates tenantFilter IS enabled");
        System.out.println("  Pattern 2: WHERE deleted_at=0 (no store_id clause)");
        System.out.println("    → Indicates tenantFilter NOT enabled");

        // ====================================================================
        // FINAL SUMMARY
        // ====================================================================

        System.out.println();
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("DIAGNOSTIC SUMMARY");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println();
        System.out.println("VERIFIED:");
        if (store1UserInResponse) {
            System.out.println("  ❌ Tenant isolation is BROKEN");
            System.out.println("     Store 1 user accessible from Store 2 query");
        } else {
            System.out.println("  ✓ Tenant isolation is WORKING (at HTTP response level)");
        }
        System.out.println();
        System.out.println("INFERRED:");
        System.out.println("  - If isolation broken → tenantFilter likely NOT enabled");
        System.out.println("  - If isolation working → tenantFilter likely IS enabled");
        System.out.println();
        System.out.println("TO CONFIRM:");
        System.out.println("  1. Check SQL log for WHERE store_id=? clause");
        System.out.println("  2. This test provides response-level evidence only");
        System.out.println();

    }
}