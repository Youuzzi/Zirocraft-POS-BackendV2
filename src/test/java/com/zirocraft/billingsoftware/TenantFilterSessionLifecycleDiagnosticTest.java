
package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.StoreEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.filter.TenantFilter;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@SuppressWarnings("SpellCheckingInspection")
class TenantFilterSessionLifecycleDiagnosticTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>(DockerImageName.parse("mysql:8.4"))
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

    @MockitoSpyBean
    private TenantFilter tenantFilter;

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry
    ) {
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
    void shouldInvokeTenantFilterAndReturnUsersSuccessfully()
            throws Exception {

        // 1. Create Store 2
        StoreEntity storeTwo = StoreEntity.builder()
                .tenantId("TENANT-TEST-2")
                .externalId("TEST-9C5-STORE-2")
                .name("Test Store Two")
                .address("Address Store Two")
                .phone("080000000002")
                .build();

        storeTwo = storeRepository.saveAndFlush(storeTwo);

        Assertions.assertThat(storeTwo.getId())
                .as("Store 2 must be persisted and have a valid ID")
                .isNotNull();

        // 2. Create owner for Store 2
        UserEntity storeTwoOwner = UserEntity.builder()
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

        // 3. Create user details for JWT
        UserDetails ownerDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(storeTwoOwner.getEmail())
                        .password(storeTwoOwner.getPassword())
                        .authorities("ROLE_OWNER")
                        .build();

        // 4. Generate JWT containing Store 2 ID
        String token = jwtUtil.generateToken(
                ownerDetails,
                storeTwo.getId()
        );

        // 5. Send HTTP request to admin/users endpoint
        mockMvc.perform(
                        get("/admin/users")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk());

        // 6. Verify TenantFilter's servlet-filter entry point was invoked
        verify(tenantFilter, atLeastOnce())
                .doFilter(
                        any(HttpServletRequest.class),
                        any(HttpServletResponse.class),
                        any(FilterChain.class)
                );

        // 7. Verify request-scoped tenant context is cleared afterward
        Assertions.assertThat(StoreContext.getStoreIdIfPresent())
                .as("StoreContext must be cleared after request processing")
                .isNull();
    }
}
