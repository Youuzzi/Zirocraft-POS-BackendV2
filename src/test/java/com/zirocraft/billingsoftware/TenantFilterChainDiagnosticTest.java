package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.filter.TenantFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.servlet.Filter;
import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TenantFilterChainDiagnosticTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("jwt.secret.key",
                () -> "ZirocraftStudioGokilStandardTestSecretKey2026!@#");
    }

    @Test
    void shouldInspectMockMvcFilterChain() throws Exception {

        MvcResult result = mockMvc.perform(
                get("/admin/users")
        ).andReturn();

        System.out.println("========================================");
        System.out.println("TENANT FILTER CHAIN DIAGNOSTIC");
        System.out.println("========================================");
        System.out.println("HTTP status: " + result.getResponse().getStatus());

        Field field = mockMvc.getClass()
                .getDeclaredField("filters");

        field.setAccessible(true);

        Object filtersObject = field.get(mockMvc);

        System.out.println("Filter collection type: "
                + (filtersObject == null
                ? "null"
                : filtersObject.getClass().getName()));

        if (filtersObject instanceof List<?> filters) {

            System.out.println("Filter count: " + filters.size());

            for (int i = 0; i < filters.size(); i++) {

                Object filter = filters.get(i);

                System.out.println(
                        "[" + i + "] "
                                + filter.getClass().getName()
                );

                if (filter instanceof Filter) {
                    System.out.println(
                            "    Filter interface: "
                                    + filter.getClass().getInterfaces().length
                    );
                }

                if (filter.getClass().getName()
                        .contains("TenantFilter")) {

                    System.out.println(
                            "    >>> TENANT FILTER FOUND AT INDEX "
                                    + i
                    );
                }
            }

            boolean tenantFilterPresent = filters.stream()
                    .anyMatch(filter ->
                            filter.getClass().getName()
                                    .contains("TenantFilter"));

            assertThat(tenantFilterPresent)
                    .as("TenantFilter should be present in MockMvc filter chain")
                    .isTrue();
        }

        System.out.println("========================================");
    }
}