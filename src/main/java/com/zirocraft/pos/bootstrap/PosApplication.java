package com.zirocraft.pos.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Independent Spring Boot entry point for the new POS Modular Monolith.
 *
 * <p>All component, entity, repository, and configuration-property scanning is
 * restricted to {@code com.zirocraft.pos}. The legacy application is not
 * imported or component-scanned by this runtime.
 */
@SpringBootApplication(scanBasePackages = "com.zirocraft.pos")
@EntityScan(basePackages = "com.zirocraft.pos")
@EnableJpaRepositories(basePackages = "com.zirocraft.pos")
@ConfigurationPropertiesScan(basePackages = "com.zirocraft.pos")
public class PosApplication {

    public static void main(String[] args) {
        SpringApplication.run(PosApplication.class, args);
    }
}
