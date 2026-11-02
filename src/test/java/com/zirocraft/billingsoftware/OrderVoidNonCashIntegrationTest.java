package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class OrderVoidNonCashIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_OWNER = "owner-noncash@zirocraft.test";
    private static final String EMAIL_KASIR = "kasir-noncash@zirocraft.test";

    private Long storeId;
    private Long itemId;

    @BeforeEach
    void seedStore() {
        storeId = insertStore(insertTenant(), "Toko NonCash");
        insertMembership(storeId, insertUser(EMAIL_OWNER, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");
        insertMembership(storeId, insertUser(EMAIL_KASIR, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        itemId = insertItem(storeId, insertCategory(storeId, "Minuman NonCash"), "Teh NC");
    }

    @Test
    void voidOfNonCashOrderReversesNonCashNotCash() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR, storeId);
        postAs(kasir.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftId = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeId);

        String path = "/orders/create";
        Map<String, Object> body = Map.of(
                "totalAmount", "0",
                "paymentType", "QRIS",
                "items", List.of(Map.of(
                        "itemId", jdbc.queryForObject("SELECT external_id FROM tbl_items WHERE id = ?", String.class, itemId),
                        "name", "Teh NC", "price", "15000", "qty", 1)));
        MvcResult checkout = mvc.perform(post(path).servletPath(path)
                .param("shiftId", String.valueOf(shiftId))
                .header("Authorization", "Bearer " + kasir.access())
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
        assertThat(status(checkout)).isEqualTo(200);

        Long orderId = jdbc.queryForObject("SELECT MAX(id) FROM tbl_orders WHERE store_id = ?", Long.class, storeId);
        BigDecimal total = jdbc.queryForObject("SELECT total_amount FROM tbl_orders WHERE id = ?", BigDecimal.class, orderId);
        assertThat(jdbc.queryForObject("SELECT total_sales_non_cash FROM tbl_shifts WHERE id = ?", BigDecimal.class, shiftId))
                .isEqualByComparingTo(total);

        Session owner = loginToStore(EMAIL_OWNER, storeId);
        String voidPath = "/orders/void/" + orderId;
        MvcResult voidRes = mvc.perform(delete(voidPath).servletPath(voidPath)
                .param("reason", "Salah")
                .header("Authorization", "Bearer " + owner.access())).andReturn();
        assertThat(status(voidRes)).isEqualTo(200);

        assertThat(jdbc.queryForObject("SELECT total_sales_non_cash FROM tbl_shifts WHERE id = ?", BigDecimal.class, shiftId))
                .isEqualByComparingTo("0");
        assertThat(jdbc.queryForObject("SELECT total_sales_cash FROM tbl_shifts WHERE id = ?", BigDecimal.class, shiftId))
                .isEqualByComparingTo("0");
    }

    private MvcResult postAs(String token, String path, Object body) throws Exception {
        return mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }
}