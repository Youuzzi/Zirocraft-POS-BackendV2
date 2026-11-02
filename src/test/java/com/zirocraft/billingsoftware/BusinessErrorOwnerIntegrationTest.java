package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class BusinessErrorOwnerIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "owner-biz@zirocraft.test";

    private Long storeId;

    @BeforeEach
    void seedStoreWithOwner() {
        storeId = insertStore(insertTenant(), "Toko Owner Bisnis");
        insertMembership(storeId, insertUser(EMAIL, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");
    }

    @Test
    void unknownRecipeProductIsBadRequestWithBusinessMessage() throws Exception {
        Session owner = loginToStore(EMAIL, storeId);
        String path = "/admin/recipes/item/00000000-0000-0000-0000-000000000000";

        MvcResult r = mvc.perform(get(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + owner.access())).andReturn();

        assertThat(status(r)).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("Produk tidak ditemukan");
    }

    @Test
    void wrongPathTypeIsBadRequestNotInternalError() throws Exception {
        Session owner = loginToStore(EMAIL, storeId);
        String path = "/orders/pay/abc";

        MvcResult r = mvc.perform(post(path)
                .servletPath(path)
                .param("paymentType", "CASH")
                .header("Authorization", "Bearer " + owner.access())).andReturn();

        assertThat(status(r)).isEqualTo(400);
    }

    @Test
    void malformedJsonIsBadRequestNotInternalError() throws Exception {
        Session owner = loginToStore(EMAIL, storeId);
        String path = "/admin/recipes";

        MvcResult r = mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + owner.access())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{rusak")).andReturn();

        assertThat(status(r)).isEqualTo(400);
    }
}