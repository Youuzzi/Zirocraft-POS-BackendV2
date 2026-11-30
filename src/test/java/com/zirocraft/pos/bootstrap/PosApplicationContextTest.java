package com.zirocraft.pos.bootstrap;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Smoke test proving the new POS runtime can bootstrap without scanning the
 * legacy application and without requiring a developer's local MySQL instance.
 */
@SpringBootTest(
        classes = PosApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:pos-foundation;DB_CLOSE_DELAY=-1;MODE=MySQL",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=none",
                "spring.jpa.open-in-view=false",
                "springdoc.api-docs.enabled=false",
                "springdoc.swagger-ui.enabled=false"
        }
)
@ActiveProfiles("pos")
class PosApplicationContextTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void startsTheNewPosApplicationContext() {
        assertNotNull(applicationContext);
        assertFalse(applicationContext.containsBean("billingsoftwareApplication"),
                "The new POS runtime must not component-scan the legacy application");
    }
}
