package com.zirocraft.billingsoftware;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class BillingsoftwareApplicationTests {

	@Container
	static final MySQLContainer<?> MYSQL =
			new MySQLContainer<>("mysql:8.4")
					.withDatabaseName("ziropos_test")
					.withUsername("test")
					.withPassword("test");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {

		// Database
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

		// JPA
		registry.add(
				"spring.jpa.hibernate.ddl-auto",
				() -> "create-drop"
		);

		// JWT
		// JwtUtil membutuhkan property:
		// jwt.secret.key
		registry.add(
				"jwt.secret.key",
				() -> "ZirocraftStudioGokilStandardTestSecretKey2026!@#"
		);
	}

	@Test
	void contextLoads() {
		System.out.println("========================================");
		System.out.println("ZIROCRAFT POS SPRING CONTEXT TEST");
		System.out.println("========================================");
		System.out.println("MySQL running : " + MYSQL.isRunning());
		System.out.println("JDBC URL      : " + MYSQL.getJdbcUrl());
		System.out.println("Database      : " + MYSQL.getDatabaseName());
		System.out.println("========================================");
	}
}