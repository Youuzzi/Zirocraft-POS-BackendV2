
package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.filter.JwtRequestFilter;
import com.zirocraft.billingsoftware.filter.TenantFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class TenantFilterRegistrationTest {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("ziropos_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Autowired
    private FilterRegistrationBean<TenantFilter>
            tenantFilterServletRegistration;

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
    void tenantFilterMustBeInsideSecurityChainBeforeJwtAuthentication() {
        TenantFilter tenantFilter =
                applicationContext.getBean(TenantFilter.class);

        JwtRequestFilter jwtFilter =
                applicationContext.getBean(JwtRequestFilter.class);

        List<jakarta.servlet.Filter> filters =
                securityFilterChain.getFilters();

        int tenantIndex = filters.indexOf(tenantFilter);
        int jwtIndex = filters.indexOf(jwtFilter);

        assertThat(tenantIndex)
                .as("TenantFilter must be in the security chain")
                .isGreaterThanOrEqualTo(0);

        assertThat(jwtIndex)
                .as("JwtRequestFilter must be in the security chain")
                .isGreaterThanOrEqualTo(0);

        assertThat(tenantIndex)
                .as("TenantFilter must execute before JwtRequestFilter")
                .isLessThan(jwtIndex);
    }

    @Test
    void tenantFilterMustNotBeRegisteredAsServletContainerFilter() {
        assertThat(tenantFilterServletRegistration.isEnabled())
                .as("Servlet registration must be disabled")
                .isFalse();
    }
}
