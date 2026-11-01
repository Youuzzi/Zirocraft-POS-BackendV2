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
class ShiftIsolationIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_MULTI = "multi-shift@zirocraft.test";
    private static final String EMAIL_KASIR_B = "kasir-b-shift@zirocraft.test";

    private Long storeA;
    private Long storeB;

    @BeforeEach
    void seedTwoStores() {
        storeA = insertStore(insertTenant(), "Toko A");
        storeB = insertStore(insertTenant(), "Toko B");

        Long multi = insertUser(EMAIL_MULTI, PASSWORD, "ACTIVE");
        Long kasirB = insertUser(EMAIL_KASIR_B, PASSWORD, "ACTIVE");

        insertMembership(storeA, multi, "ROLE_KASIR", "ACTIVE");
        insertMembership(storeB, multi, "ROLE_KASIR", "ACTIVE");
        insertMembership(storeB, kasirB, "ROLE_KASIR", "ACTIVE");
    }

    @Test
    void openingShiftInStoreBDoesNotCloseShiftInStoreA() throws Exception {
        Session a = loginToStore(EMAIL_MULTI, storeA);
        postAs(a.access(), "/shifts/open", Map.of("openingBalance", "100000"));

        Session b = loginToStore(EMAIL_MULTI, storeB);
        postAs(b.access(), "/shifts/open", Map.of("openingBalance", "200000"));

        assertThat(countOpenShifts(storeA)).isEqualTo(1);
        assertThat(countOpenShifts(storeB)).isEqualTo(1);
    }

    @Test
    void closingShiftOfAnotherStoreIsRejected() throws Exception {
        Session a = loginToStore(EMAIL_MULTI, storeA);
        postAs(a.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftA = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeA);

        Session kasirB = loginToStore(EMAIL_KASIR_B, storeB);
        MvcResult result = postAs(kasirB.access(), "/shifts/close",
                Map.of("shiftId", shiftA, "actualBalance", "0"));

        assertThat(status(result)).isNotEqualTo(200);
        assertThat(countOpenShifts(storeA)).isEqualTo(1);
    }

    @Test
    void addingExpenseToAnotherStoreShiftIsRejected() throws Exception {
        Session a = loginToStore(EMAIL_MULTI, storeA);
        postAs(a.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftA = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeA);

        Session kasirB = loginToStore(EMAIL_KASIR_B, storeB);
        MvcResult result = postAs(kasirB.access(), "/shifts/expense",
                Map.of("shiftId", shiftA, "description", "Es batu", "amount", "5000"));

        assertThat(status(result)).isNotEqualTo(200);
        assertThat(countOpenShifts(storeA)).isEqualTo(1);
    }

    private MvcResult postAs(String token, String path, Object body) throws Exception {
        return mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }

    private Integer countOpenShifts(Long storeId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_shifts WHERE store_id = ? AND status = 'OPEN'",
                Integer.class, storeId);
    }
}