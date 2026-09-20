package com.zirocraft.billingsoftware;

import jakarta.servlet.Filter;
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

import java.lang.reflect.Field;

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
    void shouldInspectActualMockMvcFilters() throws Exception {

        MvcResult result = mockMvc.perform(
                get("/admin/users")
        ).andReturn();

        System.out.println("========================================");
        System.out.println("TENANT FILTER CHAIN DIAGNOSTIC 9C-2B");
        System.out.println("========================================");
        System.out.println("HTTP status: " + result.getResponse().getStatus());

        Field filtersField = mockMvc.getClass()
                .getDeclaredField("filters");

        filtersField.setAccessible(true);

        Object filtersObject = filtersField.get(mockMvc);

        assertThat(filtersObject)
                .as("MockMvc filters should not be null")
                .isNotNull();

        assertThat(filtersObject)
                .as("MockMvc filters should be Filter[]")
                .isInstanceOf(Filter[].class);

        Filter[] filters = (Filter[]) filtersObject;

        System.out.println("Filter count: " + filters.length);

        boolean tenantFilterFound = false;

        for (int i = 0; i < filters.length; i++) {

            Object decorator = filters[i];

            System.out.println();
            System.out.println("[" + i + "] Wrapper:");
            System.out.println("    " + decorator.getClass().getName());

            Object actualFilter = findWrappedFilter(decorator);

            if (actualFilter == null) {
                System.out.println("    Actual filter: NOT FOUND");
                continue;
            }

            System.out.println(
                    "    Actual filter: "
                            + actualFilter.getClass().getName()
            );

            if (actualFilter.getClass()
                    .getName()
                    .equals("com.zirocraft.billingsoftware.filter.TenantFilter")) {

                tenantFilterFound = true;

                System.out.println(
                        "    >>> TENANT FILTER FOUND AT INDEX "
                                + i
                );
            }
        }

        System.out.println();
        System.out.println("TenantFilter found: " + tenantFilterFound);
        System.out.println("========================================");

        assertThat(tenantFilterFound)
                .as("TenantFilter should exist inside MockMvc filter chain")
                .isTrue();
    }

    private Object findWrappedFilter(Object decorator) {

        Class<?> currentClass = decorator.getClass();

        while (currentClass != null) {

            for (Field field : currentClass.getDeclaredFields()) {

                try {
                    field.setAccessible(true);

                    Object value = field.get(decorator);

                    if (value instanceof Filter) {
                        return value;
                    }

                } catch (IllegalAccessException ignored) {
                    // Continue searching other fields/classes.
                }
            }

            currentClass = currentClass.getSuperclass();
        }

        return null;
    }
}