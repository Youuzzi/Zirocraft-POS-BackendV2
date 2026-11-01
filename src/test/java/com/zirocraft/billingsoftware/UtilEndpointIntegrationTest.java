package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class UtilEndpointIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "kasir-util@zirocraft.test";
    private static final String BODY = "{\"password\":\"Rahasia123\"}";

    private Long storeId;

    @BeforeEach
    void seedStoreWithKasir() {
        storeId = insertStore(insertTenant(), "Toko Util");
        insertMembership(storeId, insertUser(EMAIL, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
    }

    @Test
    void anonymousIsRejectedBeforeReachingAnyHandler() throws Exception {
        MvcResult r = mvc.perform(post("/encode")
                .servletPath("/encode")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY)).andReturn();

        assertThat(status(r)).isIn(401, 403);
        assertThat(r.getResponse().getContentAsString()).doesNotContain("$2");
    }

    @Test
    void loggedInKasirGetsNotFoundNotPasswordHash() throws Exception {
        Session kasir = loginToStore(EMAIL, storeId);

        MvcResult r = mvc.perform(post("/encode")
                .servletPath("/encode")
                .header("Authorization", "Bearer " + kasir.access())
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY)).andReturn();

        assertThat(status(r)).isEqualTo(404);
        assertThat(r.getResponse().getContentAsString()).doesNotContain("$2");
    }
}