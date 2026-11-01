package com.zirocraft.billingsoftware;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Gerbang kontrak skema ZiroPOS v9.
 *
 * Konteks Spring hanya berhasil start jika setiap entity yang dipetakan
 * cocok dengan tabel dan kolom di db/v9/ziropos_v9_schema.sql
 * (spring.jpa.hibernate.ddl-auto=validate).
 *
 * Jika gagal, pesan "Schema-validation: ..." dari Hibernate berisi daftar
 * ketidaksesuaian yang tepat. Daftar itu adalah backlog Tahap B1.
 */
@SpringBootTest
@Testcontainers
class SchemaContractValidationTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_v9")
                    .withUsername("test")
                    .withPassword("test")
                    .withCopyFileToContainer(
                            MountableFile.forHostPath("db/v9/ziropos_v9_schema.sql"),
                            "/docker-entrypoint-initdb.d/01-ziropos_v9_schema.sql"
                    );

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("jwt.secret.key", () -> "ZirocraftStudioGokilStandardTestSecretKey2026!@#");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextStartsWithEntitiesMatchingV9Schema() {
        // Konteks berhasil start hanya jika validasi skema lolos.
        // Assertion ini memastikan tabel identitas benar-benar ada dan dapat dibaca.
        Integer users = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tbl_users", Integer.class);
        assertThat(users).isZero();
    }

    @Test
    void v9SchemaHasExpectedTableCount() {
        Integer tables = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE()",
                Integer.class
        );
        assertThat(tables).isEqualTo(24);
    }
}