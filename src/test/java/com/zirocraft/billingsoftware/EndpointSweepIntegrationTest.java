package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class EndpointSweepIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_OWNER = "owner-sweep@zirocraft.test";
    private static final String EMAIL_KASIR = "kasir-sweep@zirocraft.test";

    private Long storeId;

    @BeforeEach
    void seedStoreWithDataForEveryEndpoint() {
        storeId = insertStore(insertTenant(), "Toko Sweep");
        insertMembership(storeId, insertUser(EMAIL_OWNER, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");
        insertMembership(storeId, insertUser(EMAIL_KASIR, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");

        Long category = insertCategory(storeId, "Minuman Sweep");
        insertItem(storeId, category, "Kopi Sweep");
    }

    @Test
    void ownerGetsStatus200OnEveryReadEndpointWithData() throws Exception {
        // Kasir membuka shift dan membuat satu order, supaya endpoint daftar punya data.
        Session kasir = loginToStore(EMAIL_KASIR, storeId);
        postAs(kasir.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftId = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeId);
        String itemExt = jdbc.queryForObject("SELECT external_id FROM tbl_items WHERE store_id = ?", String.class, storeId);

        MvcResult checkout = checkoutAs(kasir.access(), shiftId, Map.of(
                "totalAmount", "15000",
                "paymentType", "CASH",
                "items", List.of(Map.of("itemId", itemExt, "name", "Kopi Sweep", "price", "15000", "qty", 1))));
        assertThat(status(checkout)).as("setup checkout").isEqualTo(200);

        Session owner = loginToStore(EMAIL_OWNER, storeId);

        List<String> paths = List.of(
                "/items",
                "/categories",
                "/admin/ingredients",
                "/admin/settings",
                "/admin/users",
                "/admin/audit-logs",
                "/orders/pending",
                "/orders/recent",
                "/orders/summary",
                "/orders/search?query=ORD",
                "/orders/top-products?start=2026-01-01&end=2026-12-31",
                "/shifts/history",
                "/shifts/expenses/all",
                "/admin/recipes/item/" + itemExt
        );

        List<String> failing = new ArrayList<>();
        for (String path : paths) {
            MvcResult r = getAs(owner.access(), path);
            if (status(r) != 200) {
                String body = r.getResponse().getContentAsString();
                failing.add(path + " -> " + status(r) + " " + body.substring(0, Math.min(160, body.length())));
            }
        }

        assertThat(failing).as("endpoint yang tidak 200").isEmpty();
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

    private MvcResult getAs(String token, String pathWithQuery) throws Exception {
        String servletPath = pathWithQuery.split("\\?")[0];
        return mvc.perform(get(pathWithQuery)
                .servletPath(servletPath)
                .header("Authorization", "Bearer " + token)).andReturn();
    }
}