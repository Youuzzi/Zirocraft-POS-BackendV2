package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class BusinessExceptionIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "kasir-biz@zirocraft.test";

    private Long storeId;

    @BeforeEach
    void seedStoreWithKasir() {
        storeId = insertStore(insertTenant(), "Toko Bisnis");
        insertMembership(storeId, insertUser(EMAIL, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
    }

    @Test
    void closingUnknownShiftIsBadRequestWithBusinessMessage() throws Exception {
        Session kasir = loginToStore(EMAIL, storeId);

        MvcResult r = postAs(kasir.access(), "/shifts/close",
                Map.of("shiftId", 999999L, "actualBalance", "0"));

        assertThat(status(r)).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("Shift tidak ditemukan di toko ini!");
    }

    @Test
    void payingUnknownOrderIsBadRequestWithBusinessMessage() throws Exception {
        Session kasir = loginToStore(EMAIL, storeId);
        String path = "/orders/pay/999999";

        MvcResult r = mvc.perform(post(path)
                .servletPath(path)
                .param("paymentType", "CASH")
                .header("Authorization", "Bearer " + kasir.access())).andReturn();

        assertThat(status(r)).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("Nota tidak ditemukan!");
    }

    private MvcResult postAs(String token, String path, Object body) throws Exception {
        return mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }
}