package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.filter.TenantFilter;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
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

        UserEntity storeTwoOwner =
                UserEntity.builder()
                        .storeId(2L)
                        .externalId("TEST-9C5-STORE-2")
                        .name("Store Two Owner")
                        .email("tenant.lifecycle@zirocraft.test")
                        .phone("080000000002")
                        .password("hashed-password")
                        .pin("222222")
                        .role("ROLE_OWNER")
                        .build();

        userRepository.saveAndFlush(storeTwoOwner);

        UserDetails ownerDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(storeTwoOwner.getEmail())
                        .password(storeTwoOwner.getPassword())
                        .authorities("ROLE_OWNER")
                        .build();

        String token =
                jwtUtil.generateToken(
                        ownerDetails,
                        2L
                );

        AtomicReference<Integer> tenantFilterSession =
                new AtomicReference<>();

        AtomicReference<Integer> repositorySession =
                new AtomicReference<>();

        AtomicReference<Boolean> tenantFilterTransaction =
                new AtomicReference<>();

        AtomicReference<Boolean> repositoryTransaction =
                new AtomicReference<>();

        doAnswer(invocation -> {

            Session session =
                    entityManager.unwrap(Session.class);

            tenantFilterSession.set(
                    System.identityHashCode(session)
            );

            tenantFilterTransaction.set(
                    TransactionSynchronizationManager
                            .isActualTransactionActive()
            );

            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "9C-5 TENANT FILTER"
            );

            System.out.println(
                    "Session identity: "
                            + System.identityHashCode(session)
            );

            System.out.println(
                    "Transaction active: "
                            + TransactionSynchronizationManager
                            .isActualTransactionActive()
            );

            System.out.println(
                    "tenantFilter enabled BEFORE real filter: "
                            + (
                            session.getEnabledFilter(
                                    "tenantFilter"
                            ) != null
                    )
            );

            Object result =
                    invocation.callRealMethod();

            Session afterSession =
                    entityManager.unwrap(Session.class);

            System.out.println(
                    "tenantFilter enabled AFTER real filter: "
                            + (
                            afterSession.getEnabledFilter(
                                    "tenantFilter"
                            ) != null
                    )
            );

            System.out.println(
                    "========================================"
            );

            return result;

        }).when(tenantFilter)
                .doFilter(any(), any(), any());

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

            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "9C-5 USER REPOSITORY"
            );

            System.out.println(
                    "Session identity: "
                            + System.identityHashCode(session)
            );

            System.out.println(
                    "Transaction active: "
                            + TransactionSynchronizationManager
                            .isActualTransactionActive()
            );

            System.out.println(
                    "tenantFilter enabled in repository: "
                            + (
                            session.getEnabledFilter(
                                    "tenantFilter"
                            ) != null
                    )
            );

            System.out.println(
                    "========================================"
            );

            return invocation.callRealMethod();

        }).when(userRepositorySpy)
                .findByDeletedAt(
                        anyLong(),
                        any()
                );

        mockMvc.perform(
                get("/admin/users")
                        .header(
                                "Authorization",
                                "Bearer " + token
                        )
        ).andReturn();

        System.out.println(
                "========================================"
        );

        System.out.println(
                "9C-5 FINAL COMPARISON"
        );

        System.out.println(
                "TenantFilter Session: "
                        + tenantFilterSession.get()
        );

        System.out.println(
                "Repository Session: "
                        + repositorySession.get()
        );

        System.out.println(
                "TenantFilter transaction: "
                        + tenantFilterTransaction.get()
        );

        System.out.println(
                "Repository transaction: "
                        + repositoryTransaction.get()
        );

        System.out.println(
                "========================================"
        );

        assertThat(tenantFilterSession)
                .isNotNull();

        assertThat(repositorySession)
                .isNotNull();
    }
}