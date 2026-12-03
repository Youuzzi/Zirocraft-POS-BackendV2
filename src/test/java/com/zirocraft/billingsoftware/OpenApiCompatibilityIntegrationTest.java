package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Runtime compatibility coverage for springdoc 3.x on the legacy application
 * context. The isolated POS bootstrap intentionally scans only com.zirocraft.pos
 * and currently has no REST controllers to expose.
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiCompatibilityIntegrationTest extends AbstractDatabaseIntegrationTest {

    @Test
    void authenticatedRequestReturnsGeneratedOpenApiDocument() throws Exception {
        Long tenantId = insertTenant();
        Long storeId = insertStore(tenantId, "OpenAPI Compatibility Store");
        Long userId = insertUser("openapi-compat@zirocraft.test", PASSWORD, "ACTIVE");
        insertMembership(storeId, userId, "ROLE_OWNER", "ACTIVE");

        Session session = loginToStore("openapi-compat@zirocraft.test", storeId);

        MvcResult result = mvc.perform(get("/v3/api-docs")
                .servletPath("/v3/api-docs")
                .header("Authorization", "Bearer " + session.access())
                .accept(MediaType.APPLICATION_JSON))
                .andReturn();

        assertThat(status(result)).isEqualTo(200);
        assertThat(result.getResponse().getContentType()).contains(MediaType.APPLICATION_JSON_VALUE);
        assertThat(json(result).path("openapi").asText()).startsWith("3.");
        assertThat(json(result).path("info").path("title").asText())
                .isEqualTo("ZiroPOS v9.0 - Zirocraft Omni-Platform");
    }

    @Test
    void authenticatedRequestServesSwaggerUiEntryPoint() throws Exception {
        Long tenantId = insertTenant();
        Long storeId = insertStore(tenantId, "Swagger UI Compatibility Store");
        Long userId = insertUser("swagger-ui-compat@zirocraft.test", PASSWORD, "ACTIVE");
        insertMembership(storeId, userId, "ROLE_OWNER", "ACTIVE");

        Session session = loginToStore("swagger-ui-compat@zirocraft.test", storeId);

        MvcResult result = mvc.perform(get("/swagger-ui/index.html")
                .servletPath("/swagger-ui/index.html")
                .header("Authorization", "Bearer " + session.access()))
                .andReturn();

        assertThat(status(result)).isEqualTo(200);
        assertThat(result.getResponse().getContentType()).contains("text/html");
        assertThat(result.getResponse().getContentAsString()).contains("swagger-ui");
    }
}
