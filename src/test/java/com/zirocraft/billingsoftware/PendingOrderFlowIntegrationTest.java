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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class PendingOrderFlowIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "kasir-pending@zirocraft.test";

    private Long storeId;
    private Long itemId;

    @BeforeEach
    void seedStoreWithKasirAndItem() {
        storeId = insertStore(insertTenant(), "Toko Pending");
        insertMembership(storeId, insertUser(EMAIL, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        itemId = insertItem(storeId, insertCategory(storeId, "Minuman Pending"), "Teh Pending");
    }

    @Test
    void pendingOrderAppearsInPendingListUntilPaid() throws Exception {
        Session kasir = loginToStore(EMAIL, storeId);
        Long shiftId = openShiftAndGetId(kasir.access());
        Long orderId = checkoutPendingAndGetId(kasir.access(), shiftId);
        String orderNumber = jdbc.queryForObject(
                "SELECT order_number FROM tbl_orders WHERE id = ?", String.class, orderId);

        assertThat(jdbc.queryForObject(
                "SELECT payment_status FROM tbl_orders WHERE id = ?", String.class, orderId))
                .isEqualTo("UNPAID");
        assertThat(getAs(kasir.access(), "/orders/pending").getResponse().getContentAsString())
                .contains(orderNumber);

        MvcResult pay = payAs(kasir.access(), orderId, "CASH");
        assertThat(status(pay)).as("pay pending order").isEqualTo(200);

        assertThat(getAs(kasir.access(), "/orders/pending").getResponse().getContentAsString())
                .doesNotContain(orderNumber);
        assertThat(jdbc.queryForObject(
                "SELECT payment_status FROM tbl_orders WHERE id = ?", String.class, orderId))
                .isEqualTo("PAID");
        assertThat(jdbc.queryForObject(
                "SELECT order_status FROM tbl_orders WHERE id = ?", String.class, orderId))
                .isEqualTo("COMPLETED");
    }

    @Test
    void cashFromPaidPendingOrderIsAddedToShiftOnce() throws Exception {
        Session kasir = loginToStore(EMAIL, storeId);
        Long shiftId = openShiftAndGetId(kasir.access());
        Long orderId = checkoutPendingAndGetId(kasir.access(), shiftId);
        BigDecimal orderTotal = jdbc.queryForObject(
                "SELECT total_amount FROM tbl_orders WHERE id = ?", BigDecimal.class, orderId);

        payAs(kasir.access(), orderId, "CASH");
        BigDecimal cashAfterFirstPay = shiftCash(shiftId);
        assertThat(cashAfterFirstPay).isEqualByComparingTo(orderTotal);

        MvcResult secondPay = payAs(kasir.access(), orderId, "CASH");
        assertThat(status(secondPay)).as("second pay must be rejected").isNotEqualTo(200);
        assertThat(shiftCash(shiftId)).isEqualByComparingTo(cashAfterFirstPay);
    }

    private Long openShiftAndGetId(String token) throws Exception {
        postAs(token, "/shifts/open", Map.of("openingBalance", "100000"));
        return jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeId);
    }

    private Long checkoutPendingAndGetId(String token, Long shiftId) throws Exception {
        String itemExt = jdbc.queryForObject(
                "SELECT external_id FROM tbl_items WHERE id = ?", String.class, itemId);
        MvcResult checkout = checkoutAs(token, shiftId, Map.of(
                "totalAmount", "15000",
                "paymentType", "PENDING",
                "items", List.of(Map.of("itemId", itemExt, "name", "Teh Pending", "price", "15000", "qty", 1))));
        assertThat(status(checkout)).as("checkout pending").isEqualTo(200);
        return jdbc.queryForObject("SELECT id FROM tbl_orders WHERE store_id = ?", Long.class, storeId);
    }

    private BigDecimal shiftCash(Long shiftId) {
        return jdbc.queryForObject(
                "SELECT total_sales_cash FROM tbl_shifts WHERE id = ?", BigDecimal.class, shiftId);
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

    private MvcResult payAs(String token, Long orderId, String paymentType) throws Exception {
        String path = "/orders/pay/" + orderId;
        return mvc.perform(post(path)
                .servletPath(path)
                .param("paymentType", paymentType)
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private MvcResult getAs(String token, String path) throws Exception {
        return mvc.perform(get(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
    }
}