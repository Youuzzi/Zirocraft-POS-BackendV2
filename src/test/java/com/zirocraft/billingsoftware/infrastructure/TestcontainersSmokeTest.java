package com.zirocraft.billingsoftware.infrastructure;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class TestcontainersSmokeTest {

    @Container
    static final MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.0.44")
                    .withDatabaseName("ziropos_test")
                    .withUsername("test")
                    .withPassword("test");

    @Test
    void mysqlContainerShouldStart() {
        assertTrue(mysql.isRunning());

        System.out.println("========================================");
        System.out.println("ZIROPOS TESTCONTAINERS SMOKE TEST");
        System.out.println("========================================");
        System.out.println("MySQL running : " + mysql.isRunning());
        System.out.println("JDBC URL      : " + mysql.getJdbcUrl());
        System.out.println("Database      : " + mysql.getDatabaseName());
        System.out.println("========================================");
    }
}