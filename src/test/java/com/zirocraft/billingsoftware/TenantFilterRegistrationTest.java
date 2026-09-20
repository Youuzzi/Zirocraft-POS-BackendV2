package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.filter.TenantFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TenantFilterRegistrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void shouldHaveTenantFilterBean() {

        TenantFilter tenantFilter =
                applicationContext.getBean(TenantFilter.class);

        assertThat(tenantFilter).isNotNull();

        System.out.println("========================================");
        System.out.println("TENANT FILTER REGISTRATION DIAGNOSTIC");
        System.out.println("========================================");
        System.out.println("TenantFilter bean : " + tenantFilter);
        System.out.println("Bean type         : " + tenantFilter.getClass().getName());
        System.out.println("========================================");
    }
}