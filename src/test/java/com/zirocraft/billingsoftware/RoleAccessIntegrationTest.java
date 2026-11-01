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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@SpringBootTest
@AutoConfigureMockMvc
class RoleAccessIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String KASIR = "role-kasir@zirocraft.test";
    private static final String KITCHEN = "role-kitchen@zirocraft.test";
    private static final String WAITER = "role-waiter@zirocraft.test";
    private static final String SUPERVISOR = "role-supervisor@zirocraft.test";

    private Long storeId;
    private Long itemId;

    @BeforeEach
    void seedStoreWithOneUserPerRole() {
        storeId = insertStore(insertTenant(), "Toko Role");
        insertMembership(storeId, insertUser(KASIR, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        insertMembership(storeId, insertUser(KITCHEN, PASSWORD, "ACTIVE"), "ROLE_KITCHEN", "ACTIVE");
        insertMembership(storeId, insertUser(WAITER, PASSWORD, "ACTIVE"), "ROLE_WAITER", "ACTIVE");
        insertMembership(storeId, insertUser(SUPERVISOR, PASSWORD, "ACTIVE"), "ROLE_SUPERVISOR", "ACTIVE");
        itemId = insertItem(storeId, insertCategory(storeId, "Minuman Role"), "Teh Role");
    }

    @Test
    void kitchenCanUpdateKitchenStatus() throws Exception {
        long[] ids = seedPendingOrder();
        Session kitchen = loginToStore(KITCHEN, storeId);

        MvcResult r = putAs(kitchen.access(),
                "/orders/" + ids[0] + "/items/" + ids[1] + "/kitchen-status", Map.of("status", "PREPARING"));

        assertThat(status(r)).isEqualTo(200);
    }

    @Test
    void kasirCannotUpdateKitchenStatus() throws Exception {
        long[] ids = seedPendingOrder();
        Session kasir = loginToStore(KASIR, storeId);

        MvcResult r = putAs(kasir.access(),
                "/orders/" + ids[0] + "/items/" + ids[1] + "/kitchen-status", Map.of("status", "PREPARING"));

        assertThat(status(r)).isIn(401, 403);
    }

    @Test
    void waiterCanUpdateFulfillmentStatus() throws Exception {
        long[] ids = seedPendingOrder();
        Session waiter = loginToStore(WAITER, storeId);

        MvcResult r = putAs(waiter.access(),
                "/orders/" + ids[0] + "/fulfillment-status", Map.of("status", "SERVED"));

        assertThat(status(r)).isEqualTo(200);
    }

    @Test
    void kitchenCannotOpenShift() throws Exception {
        Session kitchen = loginToStore(KITCHEN, storeId);

        MvcResult r = postAs(kitchen.access(), "/shifts/open", Map.of("openingBalance", "100000"));

        assertThat(status(r)).isIn(401, 403);
    }

    @Test
    void kitchenCannotReadIngredients() throws Exception {
        Session kitchen = loginToStore(KITCHEN, storeId);

        MvcResult r = getAs(kitchen.access(), "/admin/ingredients");

        assertThat(status(r)).isIn(401, 403);
    }

    @Test
    void supervisorCanReadIngredients() throws Exception {
        Session supervisor = loginToStore(SUPERVISOR, storeId);

        MvcResult r = getAs(supervisor.access(), "/admin/ingredients");

        assertThat(status(r)).isEqualTo(200);
    }

    @Test
    void kasirCannotReadAllExpenses() throws Exception {
        Session kasir = loginToStore(KASIR, storeId);

        MvcResult r = getAs(kasir.access(), "/shifts/expenses/all");

        assertThat(status(r)).isIn(401, 403);
    }

    @Test
    void supervisorCanReadAllExpenses() throws Exception {
        Session supervisor = loginToStore(SUPERVISOR, storeId);

        MvcResult r = getAs(supervisor.access(), "/shifts/expenses/all");

        assertThat(status(r)).isEqualTo(200);
    }

    // Membuat shift dan satu nota PENDING (ACTIVE, UNPAID). Mengembalikan {orderId, orderItemId}.
    private long[] seedPendingOrder() throws Exception {
        Session kasir = loginToStore(KASIR, storeId);
        postAs(kasir.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftId = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeId);
        String itemExt = jdbc.queryForObject("SELECT external_id FROM tbl_items WHERE id = ?", String.class, itemId);

        MvcResult checkout = checkoutAs(kasir.access(), shiftId, Map.of(
                "totalAmount", "15000",
                "paymentType", "PENDING",
                "items", List.of(Map.of("itemId", itemExt, "name", "Teh Role", "price", "15000", "qty", 1))));
        assertThat(status(checkout)).as("setup checkout").isEqualTo(200);

        Long orderId = jdbc.queryForObject("SELECT id FROM tbl_orders WHERE store_id = ?", Long.class, storeId);
        Long orderItemId = jdbc.queryForObject("SELECT id FROM tbl_order_items WHERE order_id = ?", Long.class, orderId);
        return new long[]{orderId, orderItemId};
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

    private MvcResult putAs(String token, String path, Map<String, String> params) throws Exception {
        return mvc.perform(put(path)
                .servletPath(path)
                .param("status", params.get("status"))
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private MvcResult getAs(String token, String path) throws Exception {
        return mvc.perform(get(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
    }
}