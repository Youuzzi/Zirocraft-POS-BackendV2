package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.entity.StoreEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TenantIsolationHttpIntegrationTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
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
    void shouldReturnOnlyUsersFromAuthenticatedStore() throws Exception {

        // =========================================================
        // CREATE STORE 1
        // =========================================================

        StoreEntity storeOne = StoreEntity.builder()
                .tenantId("TENANT-TEST-1")
                .externalId("TEST-9C-STORE-1")
                .name("Test Store One")
                .address("Address Store One")
                .phone("080000000001")
                .build();

        // =========================================================
        // CREATE STORE 2
        // =========================================================

        StoreEntity storeTwo = StoreEntity.builder()
                .tenantId("TENANT-TEST-2")
                .externalId("TEST-9C-STORE-2")
                .name("Test Store Two")
                .address("Address Store Two")
                .phone("080000000002")
                .build();

        storeOne = storeRepository.saveAndFlush(storeOne);
        storeTwo = storeRepository.saveAndFlush(storeTwo);

        // =========================================================
        // VERIFY STORE IDS WERE GENERATED
        // =========================================================

        org.assertj.core.api.Assertions.assertThat(storeOne.getId())
                .isNotNull();

        org.assertj.core.api.Assertions.assertThat(storeTwo.getId())
                .isNotNull();

        // =========================================================
        // CREATE USER FOR STORE 1
        // =========================================================

        UserEntity storeOneUser = UserEntity.builder()
                .storeId(storeOne.getId())
                .externalId("TEST-9C-USER-STORE-1")
                .name("Store One User")
                .email("store.one@zirocraft.test")
                .phone("080000000001")
                .password("hashed-password")
                .pin("111111")
                .role("ROLE_CASHIER")
                .build();

        // =========================================================
        // CREATE OWNER FOR STORE 2
        // =========================================================

        UserEntity storeTwoOwner = UserEntity.builder()
                .storeId(storeTwo.getId())
                .externalId("TEST-9C-USER-STORE-2")
                .name("Store Two Owner")
                .email("store.two.owner@zirocraft.test")
                .phone("080000000002")
                .password("hashed-password")
                .pin("222222")
                .role("ROLE_OWNER")
                .build();

        userRepository.saveAndFlush(storeOneUser);
        userRepository.saveAndFlush(storeTwoOwner);

        // =========================================================
        // JWT BELONGS TO STORE 2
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
        // REAL HTTP REQUEST
        // =========================================================

        mockMvc.perform(
                        get("/admin/users")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString(
                                "store.two.owner@zirocraft.test"
                        )
                ))
                .andExpect(content().string(
                        not(
                                containsString(
                                        "store.one@zirocraft.test"
                                )
                        )
                ));
    }
}