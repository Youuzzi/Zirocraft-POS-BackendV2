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
class ShiftResponseIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "kasir-resp@zirocraft.test";

    private Long storeId;

    @BeforeEach
    void seedStoreWithKasir() {
        storeId = insertStore(insertTenant(), "Toko Respons");
        insertMembership(storeId, insertUser(EMAIL, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
    }

    @Test
    void openShiftReturnsOkWithoutPasswordHash() throws Exception {
        Session session = loginToStore(EMAIL, storeId);

        MvcResult result = postAs(session.access(), "/shifts/open", Map.of("openingBalance", "100000"));

        assertThat(status(result)).isEqualTo(200);
        assertThat(result.getResponse().getContentAsString()).doesNotContain("\"password\"");
    }

    @Test
    void addExpenseAndCloseShiftReturnOk() throws Exception {
        Session session = loginToStore(EMAIL, storeId);
        postAs(session.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftId = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeId);

        MvcResult expense = postAs(session.access(), "/shifts/expense",
                Map.of("shiftId", shiftId, "description", "Es batu", "amount", "5000"));
        assertThat(status(expense)).isEqualTo(200);

        MvcResult close = postAs(session.access(), "/shifts/close",
                Map.of("shiftId", shiftId, "actualBalance", "95000"));
        assertThat(status(close)).isEqualTo(200);
    }

    private MvcResult postAs(String token, String path, Object body) throws Exception {
        return mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }
}