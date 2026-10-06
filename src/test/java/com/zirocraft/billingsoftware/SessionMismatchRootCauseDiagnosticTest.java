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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
    private EntityManager entityManager;

    @MockitoSpyBean
    private UserRepository userRepositorySpy;

    private RepositoryCapture repositoryCapture;

    @BeforeEach
    void setupDiagnostic() {
        repositoryCapture = new RepositoryCapture();

        doAnswer(invocation -> {
            captureRepositorySession();
            return invocation.callRealMethod();
        }).when(userRepositorySpy)
                .findByDeletedAt(
                        any(Long.class),
                        any(Pageable.class)
                );
    }

    private void captureRepositorySession() {
        repositoryCapture.captureAttempted = true;
        repositoryCapture.threadId = Thread.currentThread().threadId();
        repositoryCapture.timestamp = System.currentTimeMillis();

        try {
            Session session = entityManager.unwrap(Session.class);

            repositoryCapture.sessionIdentity = System.identityHashCode(session);
            repositoryCapture.entityManagerIdentity = System.identityHashCode(entityManager);

            Filter tenantFilter = session.getEnabledFilter("tenantFilter");
            Filter deletedFilter = session.getEnabledFilter("deletedFilter");

            repositoryCapture.tenantFilterEnabled = (tenantFilter != null);
            repositoryCapture.deletedFilterEnabled = (deletedFilter != null);

            if (tenantFilter != null) {
                System.out.println("[DIAGNOSTIC] tenantFilter aktif pada Session repository.");
            }

        } catch (Exception exception) {
            repositoryCapture.captureException =
                    exception.getClass().getName() + ": " + exception.getMessage();
        }

        try {
            repositoryCapture.storeContextValue = StoreContext.getStoreId();
        } catch (Exception exception) {
            repositoryCapture.storeContextException =
                    exception.getClass().getName() + ": " + exception.getMessage();
        }
    }

    @Test
    void diagnoseRepositorySessionTenantFilterState() throws Exception {

        System.out.println();
        System.out.println("============================================================");
        System.out.println("SESSION / TENANT FILTER ROOT CAUSE DIAGNOSTIC");
        System.out.println("============================================================");

        // STEP 1 — CREATE REAL STORES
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
        System.out.println("[STEP 1]");
        System.out.println("Store 1 ID = " + storeOne.getId());
        System.out.println("Store 2 ID = " + storeTwo.getId());

        // STEP 2 — CREATE USERS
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
        System.out.println("[STEP 2]");
        System.out.println("Store 1 user = " + storeOneUser.getEmail());
        System.out.println("Store 2 user = " + storeTwoOwner.getEmail());

        // STEP 3 — GENERATE JWT FOR STORE 2
        UserDetails ownerDetails = org.springframework.security.core.userdetails.User
                .withUsername(storeTwoOwner.getEmail())
                .password(storeTwoOwner.getPassword())
                .authorities("ROLE_OWNER")
                .build();

        String token = jwtUtil.generateToken(ownerDetails, storeTwo.getId());

        System.out.println();
        System.out.println("[STEP 3]");
        System.out.println("JWT storeId = " + storeTwo.getId());

        // STEP 4 — REAL HTTP REQUEST
        System.out.println();
        System.out.println("[STEP 4]");
        System.out.println("Executing GET /admin/users...");

        mockMvc.perform(
                        get("/admin/users")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk());

        // STEP 5 — VERIFY REPOSITORY WAS INTERCEPTED
        assertNotNull(repositoryCapture, "Repository capture object must exist");

        if (!repositoryCapture.captureAttempted) {
            throw new AssertionError(
                    "Repository diagnostic did not intercept UserRepository.findByDeletedAt()"
            );
        }

        System.out.println();
        System.out.println("[STEP 5]");
        System.out.println("Repository interception = VERIFIED");

        // STEP 6 — DISPLAY ACTUAL QUERY-TIME STATE
        System.out.println();
        System.out.println("[STEP 6]");
        System.out.println("===== QUERY-TIME SESSION STATE =====");
        System.out.println("Thread ID              : " + repositoryCapture.threadId);
        System.out.println("Timestamp              : " + repositoryCapture.timestamp);
        System.out.println("EntityManager identity : " + repositoryCapture.entityManagerIdentity);
        System.out.println("Session identity       : " + repositoryCapture.sessionIdentity);
        System.out.println("tenantFilter enabled   : " + repositoryCapture.tenantFilterEnabled);
        System.out.println("deletedFilter enabled  : " + repositoryCapture.deletedFilterEnabled);
        System.out.println("StoreContext value     : " + repositoryCapture.storeContextValue);

        if (repositoryCapture.captureException != null) {
            System.out.println("Capture exception      : " + repositoryCapture.captureException);
        }

        if (repositoryCapture.storeContextException != null) {
            System.out.println("StoreContext exception : " + repositoryCapture.storeContextException);
        }

        // STEP 7 — INTERPRETATION
        System.out.println();
        System.out.println("===== INTERPRETATION =====");

        if (Boolean.TRUE.equals(repositoryCapture.tenantFilterEnabled)) {
            System.out.println("VERIFIED:");
            System.out.println("tenantFilter AKTIF pada Session saat repository dipanggil.");
            System.out.println();
            System.out.println("KESIMPULAN:");
            System.out.println("Hipotesis 'tenantFilter hilang sebelum repository query' TIDAK terbukti.");
        } else {
            System.out.println("VERIFIED:");
            System.out.println("tenantFilter TIDAK AKTIF pada Session saat repository dipanggil.");
            System.out.println();
            System.out.println("BELUM VERIFIED:");
            System.out.println("Penyebab pastinya masih belum dipastikan.");
            System.out.println();
            System.out.println("NEXT INVESTIGATION:");
            System.out.println("Cari penyebab kenapa filter yang di-enable di Filter Layer tidak terbawa ke Repository Layer.");
        }

        System.out.println();
        System.out.println("============================================================");
        System.out.println("DIAGNOSTIC COMPLETE");
        System.out.println("============================================================");
    }

    private static class RepositoryCapture {
        boolean captureAttempted;
        Integer sessionIdentity;
        Integer entityManagerIdentity;
        Long threadId;
        Long timestamp;
        Boolean tenantFilterEnabled;
        Boolean deletedFilterEnabled;
        Long tenantIdParameter;
        Long storeContextValue;
        String captureException;
        String storeContextException;
    }
}