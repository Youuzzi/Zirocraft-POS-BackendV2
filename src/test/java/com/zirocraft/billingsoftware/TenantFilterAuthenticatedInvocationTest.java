package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.filter.TenantFilter;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.springframework.security.core.userdetails.UserDetails;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TenantFilterAuthenticatedInvocationTest {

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

    @MockitoSpyBean
    private TenantFilter tenantFilter;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add(
                "jwt.secret.key",
                () -> "ZirocraftStudioGokilStandardTestSecretKey2026!@#"
        );
    }

    @Test
    void shouldInvokeTenantFilterForAuthenticatedRequest() throws Exception {

        UserEntity storeTwoOwner = UserEntity.builder()
                .storeId(2L)
                .externalId("TEST-9C3-STORE-2")
                .name("Store Two Owner")
                .email("tenant.authenticated@zirocraft.test")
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
                jwtUtil.generateToken(ownerDetails, 2L);

        mockMvc.perform(
                get("/admin/users")
                        .header("Authorization", "Bearer " + token)
        ).andReturn();

        verify(tenantFilter, atLeastOnce())
                .doFilter(any(), any(), any());
    }
}