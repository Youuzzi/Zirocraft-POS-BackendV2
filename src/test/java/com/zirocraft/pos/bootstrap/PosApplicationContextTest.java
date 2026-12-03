package com.zirocraft.pos.bootstrap;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Smoke test proving the POS profile resolves its dedicated datasource
 * configuration, starts independently, and never scans the legacy application.
 */
@SpringBootTest(
        classes = PosApplication.class,
        properties = {
                "POS_DB_URL=jdbc:h2:mem:pos-foundation;DB_CLOSE_DELAY=-1;MODE=MySQL",
                "POS_DB_USERNAME=sa",
                "POS_DB_PASSWORD=",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "springdoc.api-docs.enabled=false",
                "springdoc.swagger-ui.enabled=false"
        }
)
@ActiveProfiles("pos")
class PosApplicationContextTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private Environment environment;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void startsTheNewPosApplicationContext() {
        assertNotNull(applicationContext);
        assertFalse(applicationContext.containsBean("billingsoftwareApplication"),
                "The new POS runtime must not component-scan the legacy application");
    }

    @Test
    void resolvesDedicatedPosDatasourceAndUsesValidateSchemaMode() {
        assertEquals(
                "jdbc:h2:mem:pos-foundation;DB_CLOSE_DELAY=-1;MODE=MySQL",
                environment.getProperty("spring.datasource.url")
        );
        assertEquals("validate", environment.getProperty("spring.jpa.hibernate.ddl-auto"));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT 1", Integer.class));
    }
}
