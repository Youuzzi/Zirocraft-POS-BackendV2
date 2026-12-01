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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@SpringBootTest
@AutoConfigureMockMvc
class OrderWriteIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_OWNER_A = "owner-order-a@zirocraft.test";
    private static final String EMAIL_KASIR_A = "kasir-order-a@zirocraft.test";
    private static final String EMAIL_OWNER_B = "owner-order-b@zirocraft.test";

    private Long storeA;
    private Long storeB;
    private Long itemA;
    private Long itemB;
    private Long itemC;

    @BeforeEach
    void seedTwoStores() {
        storeA = insertStore(insertTenant(), "Toko Order A");
        storeB = insertStore(insertTenant(), "Toko Order B");

        insertMembership(storeA, insertUser(EMAIL_OWNER_A, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");
        insertMembership(storeA, insertUser(EMAIL_KASIR_A, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        insertMembership(storeB, insertUser(EMAIL_OWNER_B, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");

        itemA = insertItem(storeA, insertCategory(storeA, "Minuman Order A"), "Teh A");
        itemB = insertItem(storeB, insertCategory(storeB, "Minuman Order B"), "Teh B");
        itemC = insertItem(storeA, insertCategory(storeA, "Minuman Order C"), "Teh C");
    }

    @Test
    void voidRestoresStockAndCashForCashOrder() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        assertThat(status(checkoutAs(kasir.access(), shiftId, "CASH", itemA, 2))).isEqualTo(200);
        Long orderId = lastOrderId();
        BigDecimal total = orderTotal(orderId);

        assertThat(stockOf(itemA)).isEqualByComparingTo("8");
        assertThat(shiftCash(shiftId)).isEqualByComparingTo(total);

        Session owner = loginToStore(EMAIL_OWNER_A, storeA);
        assertThat(status(voidAs(owner.access(), orderId, "Salah input"))).isEqualTo(200);

        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        assertThat(shiftCash(shiftId)).isEqualByComparingTo("0");
        assertThat(orderStatus(orderId)).isEqualTo("VOID");
    }

    @Test
    void voidOfPendingOrderRestoresStockWithoutTouchingShift() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        assertThat(status(checkoutAs(kasir.access(), shiftId, "PENDING", itemA, 2))).isEqualTo(200);
        Long orderId = lastOrderId();
        assertThat(stockOf(itemA)).isEqualByComparingTo("8");

        Session owner = loginToStore(EMAIL_OWNER_A, storeA);
        assertThat(status(voidAs(owner.access(), orderId, "Batal"))).isEqualTo(200);

        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        assertThat(shiftCash(shiftId)).isEqualByComparingTo("0");
        assertThat(shiftNonCash(shiftId)).isEqualByComparingTo("0");
    }

    @Test
    void ownerOfAnotherStoreCannotVoidOrder() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        assertThat(status(checkoutAs(kasir.access(), shiftId, "CASH", itemA, 2))).isEqualTo(200);
        Long orderId = lastOrderId();

        Session ownerB = loginToStore(EMAIL_OWNER_B, storeB);
        MvcResult r = voidAs(ownerB.access(), orderId, "Coba");

        assertThat(status(r)).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("Nota tidak ditemukan!");
        assertThat(orderStatus(orderId)).isEqualTo("COMPLETED");
        assertThat(stockOf(itemA)).isEqualByComparingTo("8");
    }

    @Test
    void kasirCannotVoidOrder() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        assertThat(status(checkoutAs(kasir.access(), shiftId, "CASH", itemA, 2))).isEqualTo(200);
        Long orderId = lastOrderId();

        assertThat(status(voidAs(kasir.access(), orderId, "Coba"))).isIn(401, 403);
        assertThat(orderStatus(orderId)).isEqualTo("COMPLETED");
    }

    @Test
    void updateOrderAdjustsStockByQuantityDelta() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        assertThat(status(checkoutAs(kasir.access(), shiftId, "PENDING", itemA, 2))).isEqualTo(200);
        Long orderId = lastOrderId();
        assertThat(stockOf(itemA)).isEqualByComparingTo("8");

        MvcResult upd = updateAs(kasir.access(), orderId, "PENDING", itemA, 5);

        assertThat(status(upd)).isEqualTo(200);
        assertThat(stockOf(itemA)).isEqualByComparingTo("5");
        assertThat(subTotal(orderId)).isEqualByComparingTo("75000");
    }

    @Test
    void updatePendingOrderReleasesStockAndRemovesOmittedItems() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        assertThat(status(checkoutAs(kasir.access(), shiftId, "PENDING", itemA, 2))).isEqualTo(200);
        Long orderId = lastOrderId();

        assertThat(stockOf(itemA)).isEqualByComparingTo("8");
        assertThat(stockOf(itemC)).isEqualByComparingTo("10");
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_order_items WHERE order_id = ? AND item_id = ?",
                Integer.class, orderId, itemA)).isEqualTo(1);

        MvcResult update = updateReplacingItemAs(kasir.access(), orderId, "PENDING", itemC, 3);

        assertThat(status(update)).isEqualTo(200);
        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        assertThat(stockOf(itemC)).isEqualByComparingTo("7");
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_order_items WHERE order_id = ? AND item_id = ?",
                Integer.class, orderId, itemA)).isZero();
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_order_items WHERE order_id = ? AND item_id = ?",
                Integer.class, orderId, itemC)).isEqualTo(1);
        assertThat(subTotal(orderId)).isEqualByComparingTo("45000");
    }

    @Test
    void voidedPendingOrderCannotBePaid() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        assertThat(status(checkoutAs(kasir.access(), shiftId, "PENDING", itemA, 2))).isEqualTo(200);
        Long orderId = lastOrderId();

        Session owner = loginToStore(EMAIL_OWNER_A, storeA);
        assertThat(status(voidAs(owner.access(), orderId, "Dibatalkan"))).isEqualTo(200);

        MvcResult payment = payAs(kasir.access(), orderId, "CASH");

        assertThat(status(payment)).isEqualTo(400);
        assertThat(orderStatus(orderId)).isEqualTo("VOID");
        assertThat(jdbc.queryForObject("SELECT payment_status FROM tbl_orders WHERE id = ?", String.class, orderId))
                .isEqualTo("UNPAID");
        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        assertThat(shiftCash(shiftId)).isEqualByComparingTo("0");
        assertThat(shiftNonCash(shiftId)).isEqualByComparingTo("0");
    }

    @Test
    void checkoutRejectsDuplicateCartItemsBeforeStockMutation() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        String itemExternalId = externalIdOf("tbl_items", itemA);
        Map<String, Object> duplicateLine = Map.of(
                "itemId", itemExternalId, "name", "Teh A", "price", "15000", "qty", 1);
        Map<String, Object> body = Map.of(
                "totalAmount", "0",
                "paymentType", "CASH",
                "items", List.of(duplicateLine, duplicateLine));
        String path = "/orders/create";

        MvcResult checkout = mvc.perform(post(path)
                .servletPath(path)
                .param("shiftId", String.valueOf(shiftId))
                .header("Authorization", "Bearer " + kasir.access())
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();

        assertThat(status(checkout)).isEqualTo(400);
        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        Integer orders = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_orders WHERE store_id = ?", Integer.class, storeA);
        assertThat(orders).isZero();
    }

    @Test
    void checkoutRejectsNonPositiveQuantityBeforeStockMutation() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());

        MvcResult checkout = checkoutAs(kasir.access(), shiftId, "CASH", itemA, 0);

        assertThat(status(checkout)).isEqualTo(400);
        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        Integer orders = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_orders WHERE store_id = ?", Integer.class, storeA);
        assertThat(orders).isZero();
    }

    @Test
    void checkoutRejectsUnknownPaymentMethodBeforeStockMutation() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());

        MvcResult checkout = checkoutAs(kasir.access(), shiftId, "NOT_A_PAYMENT_METHOD", itemA, 1);

        assertThat(status(checkout)).isEqualTo(400);
        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        Integer orders = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_orders WHERE store_id = ?", Integer.class, storeA);
        assertThat(orders).isZero();
    }

    @Test
    void checkoutRejectsItemFromAnotherStore() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());

        MvcResult r = checkoutAs(kasir.access(), shiftId, "CASH", itemB, 1);

        assertThat(status(r)).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("hilang dari radar");
        assertThat(stockOf(itemB)).isEqualByComparingTo("10");
        Integer orders = jdbc.queryForObject("SELECT COUNT(*) FROM tbl_orders WHERE store_id = ?", Integer.class, storeA);
        assertThat(orders).isEqualTo(0);
    }

    @Test
    void checkoutOnClosedShiftIsRejectedBeforeStockMutation() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        Long shiftId = openShift(kasir.access());
        MvcResult close = postAs(kasir.access(), "/shifts/close",
                Map.of("shiftId", shiftId, "actualBalance", "100000"));
        assertThat(status(close)).isEqualTo(200);

        MvcResult checkout = checkoutAs(kasir.access(), shiftId, "CASH", itemA, 1);

        assertThat(status(checkout)).isEqualTo(400);
        assertThat(stockOf(itemA)).isEqualByComparingTo("10");
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_orders WHERE store_id = ?", Integer.class, storeA)).isZero();
    }

    // ---------- helpers ----------

    private Long openShift(String token) throws Exception {
        postAs(token, "/shifts/open", Map.of("openingBalance", "100000"));
        return jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeA);
    }

    private Long lastOrderId() {
        return jdbc.queryForObject("SELECT MAX(id) FROM tbl_orders WHERE store_id = ?", Long.class, storeA);
    }

    private String externalIdOf(String table, Long id) {
        return jdbc.queryForObject("SELECT external_id FROM " + table + " WHERE id = ?", String.class, id);
    }

    private BigDecimal stockOf(Long itemId) {
        return jdbc.queryForObject("SELECT stock FROM tbl_items WHERE id = ?", BigDecimal.class, itemId);
    }

    private BigDecimal orderTotal(Long orderId) {
        return jdbc.queryForObject("SELECT total_amount FROM tbl_orders WHERE id = ?", BigDecimal.class, orderId);
    }

    private BigDecimal subTotal(Long orderId) {
        return jdbc.queryForObject("SELECT sub_total FROM tbl_orders WHERE id = ?", BigDecimal.class, orderId);
    }

    private String orderStatus(Long orderId) {
        return jdbc.queryForObject("SELECT order_status FROM tbl_orders WHERE id = ?", String.class, orderId);
    }

    private BigDecimal shiftCash(Long shiftId) {
        return jdbc.queryForObject("SELECT total_sales_cash FROM tbl_shifts WHERE id = ?", BigDecimal.class, shiftId);
    }

    private BigDecimal shiftNonCash(Long shiftId) {
        return jdbc.queryForObject("SELECT total_sales_non_cash FROM tbl_shifts WHERE id = ?", BigDecimal.class, shiftId);
    }

    private String orderBody(String paymentType, Long itemId, int qty) throws Exception {
        Map<String, Object> body = Map.of(
                "totalAmount", "0",
                "paymentType", paymentType,
                "items", List.of(Map.of(
                        "itemId", externalIdOf("tbl_items", itemId),
                        "name", "Teh",
                        "price", "15000",
                        "qty", qty)));
        return JSON.writeValueAsString(body);
    }

    private MvcResult checkoutAs(String token, Long shiftId, String paymentType, Long itemId, int qty) throws Exception {
        String path = "/orders/create";
        return mvc.perform(post(path)
                .servletPath(path)
                .param("shiftId", String.valueOf(shiftId))
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderBody(paymentType, itemId, qty))).andReturn();
    }

    private MvcResult updateAs(String token, Long orderId, String paymentType, Long itemId, int qty) throws Exception {
        String path = "/orders/update/" + orderId;
        return mvc.perform(put(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderBody(paymentType, itemId, qty))).andReturn();
    }

    private MvcResult updateReplacingItemAs(String token, Long orderId, String paymentType,
                                            Long itemId, int qty) throws Exception {
        String path = "/orders/update/" + orderId;
        Map<String, Object> body = Map.of(
                "totalAmount", "0",
                "paymentType", paymentType,
                "items", List.of(Map.of(
                        "itemId", externalIdOf("tbl_items", itemId),
                        "name", "Teh C",
                        "price", "15000",
                        "qty", qty)));
        return mvc.perform(put(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }

    private MvcResult payAs(String token, Long orderId, String paymentType) throws Exception {
        String path = "/orders/pay/" + orderId;
        return mvc.perform(post(path)
                .servletPath(path)
                .param("paymentType", paymentType)
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private MvcResult voidAs(String token, Long orderId, String reason) throws Exception {
        String path = "/orders/void/" + orderId;
        return mvc.perform(delete(path)
                .servletPath(path)
                .param("reason", reason)
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private MvcResult postAs(String token, String path, Object body) throws Exception {
        return mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }
}