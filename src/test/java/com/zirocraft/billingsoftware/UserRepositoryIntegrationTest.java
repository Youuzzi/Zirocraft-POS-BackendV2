package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class UserRepositoryIntegrationTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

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
    void shouldSaveAndFindUserByEmail() {

        UserEntity user = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-001")
                .name("Test User")
                .email("test.user@zirocraft.test")
                .phone("080000000001")
                .password("hashed-password")
                .pin("1234")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(user);

        Optional<UserEntity> result =
                userRepository.findByEmailAndDeletedAt(
                        "test.user@zirocraft.test",
                        0L
                );

        assertThat(result).isPresent();

        UserEntity foundUser = result.get();

        assertThat(foundUser.getId()).isNotNull();
        assertThat(foundUser.getExternalId())
                .isEqualTo("TEST-USER-001");
        assertThat(foundUser.getName())
                .isEqualTo("Test User");
        assertThat(foundUser.getEmail())
                .isEqualTo("test.user@zirocraft.test");
        assertThat(foundUser.getStoreId())
                .isEqualTo(1L);
        assertThat(foundUser.getDeletedAt())
                .isEqualTo(0L);
    }

    @Test
    void shouldNotFindSoftDeletedUser() {

        UserEntity user = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-002")
                .name("Deleted User")
                .email("deleted.user@zirocraft.test")
                .phone("080000000002")
                .password("hashed-password")
                .pin("5678")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(user);

        // Pastikan user awalnya masih aktif
        Optional<UserEntity> activeUser =
                userRepository.findByEmailAndDeletedAt(
                        "deleted.user@zirocraft.test",
                        0L
                );

        assertThat(activeUser).isPresent();

        // Soft delete menggunakan mekanisme repository/JPA
        userRepository.delete(user);
        userRepository.flush();

        // Setelah soft delete, deleted_at bukan lagi 0
        Optional<UserEntity> deletedUser =
                userRepository.findByEmailAndDeletedAt(
                        "deleted.user@zirocraft.test",
                        0L
                );

        assertThat(deletedUser).isEmpty();
    }

    @Test
    void shouldFindUserByExternalId() {

        UserEntity user = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-003")
                .name("External ID User")
                .email("external.id@zirocraft.test")
                .phone("080000000003")
                .password("hashed-password")
                .pin("7890")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(user);

        Optional<UserEntity> result =
                userRepository.findByExternalIdAndDeletedAt(
                        "TEST-USER-003",
                        0L
                );

        assertThat(result).isPresent();

        UserEntity foundUser = result.get();

        assertThat(foundUser.getExternalId())
                .isEqualTo("TEST-USER-003");

        assertThat(foundUser.getEmail())
                .isEqualTo("external.id@zirocraft.test");

        assertThat(foundUser.getStoreId())
                .isEqualTo(1L);

        assertThat(foundUser.getDeletedAt())
                .isEqualTo(0L);
    }

    @Test
    void shouldCheckPinExistsForStore() {

        UserEntity user = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-004")
                .name("PIN User")
                .email("pin.user@zirocraft.test")
                .phone("080000000004")
                .password("hashed-password")
                .pin("1234")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(user);

        boolean exists =
                userRepository.existsByPinAndStoreIdAndDeletedAt(
                        "1234",
                        1L,
                        0L
                );

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseForWrongPin() {

        UserEntity user = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-005")
                .name("Wrong PIN User")
                .email("wrong.pin@zirocraft.test")
                .phone("080000000005")
                .password("hashed-password")
                .pin("1234")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(user);

        boolean exists =
                userRepository.existsByPinAndStoreIdAndDeletedAt(
                        "9999",
                        1L,
                        0L
                );

        assertThat(exists).isFalse();
    }

    @Test
    void shouldNotFindPinFromAnotherStore() {

        UserEntity user = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-006")
                .name("Another Store User")
                .email("another.store@zirocraft.test")
                .phone("080000000006")
                .password("hashed-password")
                .pin("1234")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(user);

        boolean exists =
                userRepository.existsByPinAndStoreIdAndDeletedAt(
                        "1234",
                        2L,
                        0L
                );

        assertThat(exists).isFalse();
    }

    @Test
    void shouldNotFindPinFromSoftDeletedUser() {

        UserEntity user = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-007")
                .name("Soft Deleted PIN User")
                .email("soft.deleted.pin@zirocraft.test")
                .phone("080000000007")
                .password("hashed-password")
                .pin("4321")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(user);

        boolean activeExists =
                userRepository.existsByPinAndStoreIdAndDeletedAt(
                        "4321",
                        1L,
                        0L
                );

        assertThat(activeExists).isTrue();

        userRepository.delete(user);
        userRepository.flush();

        boolean deletedExists =
                userRepository.existsByPinAndStoreIdAndDeletedAt(
                        "4321",
                        1L,
                        0L
                );

        assertThat(deletedExists).isFalse();
    }

    @Test
    void shouldVerifySupervisorOnlyForAllowedRoles() {

        UserEntity supervisor = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-008")
                .name("Supervisor User")
                .email("supervisor.test@zirocraft.test")
                .phone("080000000008")
                .password("hashed-password")
                .pin("1111")
                .role("ROLE_SUPERVISOR")
                .build();

        UserEntity cashier = UserEntity.builder()
                .storeId(1L)
                .externalId("TEST-USER-009")
                .name("Cashier User")
                .email("cashier.test@zirocraft.test")
                .phone("080000000009")
                .password("hashed-password")
                .pin("2222")
                .role("ROLE_CASHIER")
                .build();

        userRepository.saveAndFlush(supervisor);
        userRepository.saveAndFlush(cashier);

        boolean supervisorResult =
                userRepository.verifySupervisor("1111", 1L);

        boolean cashierResult =
                userRepository.verifySupervisor("2222", 1L);

        assertThat(supervisorResult).isTrue();
        assertThat(cashierResult).isFalse();
    }

    @Test
    @Transactional
    void shouldHideUserFromAnotherStoreWhenTenantFilterIsEnabled() {
        String email = "tenant-filter@zirocraft.test";

        UserEntity storeOneUser = UserEntity.builder()
                .name("Store One User")
                .email(email)
                .externalId("TEST-TENANT-FILTER-001")
                .password("password")
                .pin("123456")
                .role("ROLE_CASHIER")
                .storeId(1L)
                .build();

        userRepository.saveAndFlush(storeOneUser);

        entityManager.clear();

        Session session = entityManager.unwrap(Session.class);

        session.enableFilter("tenantFilter")
                .setParameter("tenantId", 2L);

        session.enableFilter("deletedFilter");

        Optional<UserEntity> result =
                userRepository.findByEmailAndDeletedAt(email, 0L);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void shouldSeeUserFromAnotherStoreWhenTenantFilterIsDisabled() {
        String email = "tenant-filter-disabled@zirocraft.test";

        UserEntity storeOneUser = UserEntity.builder()
                .name("Store One User")
                .email(email)
                .externalId("TEST-TENANT-FILTER-002")
                .password("password")
                .pin("123456")
                .role("ROLE_CASHIER")
                .storeId(1L)
                .build();

        userRepository.saveAndFlush(storeOneUser);

        entityManager.clear();

        Session session = entityManager.unwrap(Session.class);

        session.disableFilter("tenantFilter");
        session.enableFilter("deletedFilter");

        Optional<UserEntity> result =
                userRepository.findByEmailAndDeletedAt(email, 0L);

        assertThat(result).isPresent();
        assertThat(result.get().getStoreId()).isEqualTo(1L);
    }
}