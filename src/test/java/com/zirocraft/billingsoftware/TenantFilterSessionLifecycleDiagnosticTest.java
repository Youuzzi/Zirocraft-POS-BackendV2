package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.entity.StoreEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.filter.TenantFilter;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.Assertions;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.atLeastOnce;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TenantFilterSessionLifecycleDiagnosticTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoSpyBean
    private TenantFilter tenantFilter;

    @MockitoSpyBean
    private UserRepository userRepositorySpy;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                MYSQL::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                MYSQL::getUsername
        );

        registry.add(
                "spring.datasource.password",
                MYSQL::getPassword
        );

        registry.add(
                "spring.datasource.driver-class-name",
                MYSQL::getDriverClassName
        );

        registry.add(
                "spring.jpa.hibernate.ddl-auto",
                () -> "create-drop"
        );

        registry.add(
                "jwt.secret.key",
                () -> "ZirocraftStudioGokilStandardTestSecretKey2026!@#"
        );
    }

    @Test
    void shouldCompareTenantFilterAndRepositorySessionLifecycle()
            throws Exception {

        // =========================================================
        // CREATE REAL STORE
        // =========================================================

        StoreEntity storeTwo = StoreEntity.builder()
                .tenantId("TENANT-TEST-2")
                .externalId("TEST-9C5-STORE-2")
                .name("Test Store Two")
                .address("Address Store Two")
                .phone("080000000002")
                .build();

        storeTwo = storeRepository.saveAndFlush(storeTwo);

        Assertions.assertThat(storeTwo.getId())
                .isNotNull();

        // =========================================================
        // CREATE OWNER
        // =========================================================

        UserEntity storeTwoOwner =
                UserEntity.builder()
                        .storeId(storeTwo.getId())
                        .externalId("TEST-9C5-USER-STORE-2")
                        .name("Store Two Owner")
                        .email("tenant.lifecycle@zirocraft.test")
                        .phone("080000000002")
                        .password("hashed-password")
                        .pin("222222")
                        .role("ROLE_OWNER")
                        .build();

        userRepository.saveAndFlush(storeTwoOwner);

        // =========================================================
        // JWT
        // =========================================================

        UserDetails ownerDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(storeTwoOwner.getEmail())
                        .password(storeTwoOwner.getPassword())
                        .authorities("ROLE_OWNER")
                        .build();

        String token =
                jwtUtil.generateToken(
                        ownerDetails,
                        storeTwo.getId()
                );

        // =========================================================
        // DIAGNOSTIC REFERENCES
        // =========================================================

        AtomicReference<Integer> repositorySession =
                new AtomicReference<>();

        AtomicReference<Boolean> repositoryTransaction =
                new AtomicReference<>();

        AtomicReference<Boolean> repositoryTenantFilter =
                new AtomicReference<>();

        // =========================================================
        // OBSERVE REAL REPOSITORY EXECUTION
        // =========================================================

        doAnswer(invocation -> {

            Session session =
                    entityManager.unwrap(Session.class);

            repositorySession.set(
                    System.identityHashCode(session)
            );

            repositoryTransaction.set(
                    TransactionSynchronizationManager
                            .isActualTransactionActive()
            );

            repositoryTenantFilter.set(
                    session.getEnabledFilter("tenantFilter") != null
            );

            System.out.println("========================================");
            System.out.println("TENANT SESSION LIFECYCLE DIAGNOSTIC");
            System.out.println("========================================");
            System.out.println(
                    "Repository Session identity: "
                            + System.identityHashCode(session)
            );
            System.out.println(
                    "Repository transaction active: "
                            + repositoryTransaction.get()
            );
            System.out.println(
                    "tenantFilter enabled in repository: "
                            + repositoryTenantFilter.get()
            );
            System.out.println("========================================");

            return invocation.callRealMethod();

        }).when(userRepositorySpy)
                .findByDeletedAt(
                        anyLong(),
                        any()
                );

        // =========================================================
        // REAL HTTP REQUEST
        // =========================================================

        mockMvc.perform(
                get("/admin/users")
                        .header(
                                "Authorization",
                                "Bearer " + token
                        )
        ).andReturn();

        // =========================================================
        // VERIFY TENANT FILTER WAS ACTUALLY INVOKED
        // =========================================================

        verify(tenantFilter, atLeastOnce())
                .doFilter(any(), any(), any());

        // =========================================================
        // FINAL DIAGNOSTIC
        // =========================================================

        System.out.println("========================================");
        System.out.println("FINAL SESSION DIAGNOSTIC");
        System.out.println("========================================");
        System.out.println(
                "Repository Session: "
                        + repositorySession.get()
        );
        System.out.println(
                "Repository transaction: "
                        + repositoryTransaction.get()
        );
        System.out.println(
                "Repository tenantFilter enabled: "
                        + repositoryTenantFilter.get()
        );
        System.out.println("========================================");

        Assertions.assertThat(repositorySession.get())
                .isNotNull();

        Assertions.assertThat(repositoryTransaction.get())
                .isNotNull();

        Assertions.assertThat(repositoryTenantFilter.get())
                .isNotNull();
    }
}