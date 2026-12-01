package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class OrderResponseIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "kasir-order@zirocraft.test";

    private Long storeId;
    private Long itemId;

    @BeforeEach
    void seedStoreWithKasirAndItem() {
        storeId = insertStore(insertTenant(), "Toko Order");
        insertMembership(storeId, insertUser(EMAIL, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        Long category = insertCategory(storeId, "Minuman");
        itemId = insertItem(storeId, category, "Kopi Susu");
    }

    @Test
    void checkoutReturnsOkAndPersistsOrder() throws Exception {
        Session session = loginToStore(EMAIL, storeId);
        postAs(session.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftId = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeId);
        String itemExt = jdbc.queryForObject("SELECT external_id FROM tbl_items WHERE id = ?", String.class, itemId);

        MvcResult checkout = checkoutAs(session.access(), shiftId, Map.of(
                "totalAmount", "15000",
                "paymentType", "CASH",
                "items", List.of(Map.of(
                        "itemId", itemExt,
                        "name", "Kopi Susu",
                        "price", "15000",
                        "qty", 1))));

        assertThat(status(checkout)).isEqualTo(200);
        assertThat(countOrders(storeId)).isEqualTo(1);
        String response = checkout.getResponse().getContentAsString();
        assertThat(response).contains("itemNameSnapshot");
        assertThat(response).doesNotContain("\"cost\"");
        assertThat(response).doesNotContain("\"costSnapshot\"");
        assertThat(response).doesNotContain("\"stock\"");
        assertThat(response).doesNotContain("\"item\":");
        assertThat(response).doesNotContain("\"openingBalance\"");
        assertThat(response).doesNotContain("\"totalSales\"");
        assertThat(response).doesNotContain("\"actualBalance\"");
        assertThat(response).doesNotContain("\"expectedBalance\"");
        assertThat(response).doesNotContain("\"email\"");
        assertThat(response).doesNotContain("\"phone\"");
    }

    private MvcResult postAs(String token, String path, Object body) throws Exception {
        return mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }

    private MvcResult checkoutAs(String token, Long shiftId, Object body) throws Exception {
        return mvc.perform(post("/orders/create")
                .servletPath("/orders/create")
                .param("shiftId", String.valueOf(shiftId))
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }

    private Integer countOrders(Long storeId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM tbl_orders WHERE store_id = ?", Integer.class, storeId);
    }
}
