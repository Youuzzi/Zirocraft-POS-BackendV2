package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogWriteIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_OWNER_A = "owner-write-a@zirocraft.test";
    private static final String EMAIL_OWNER_B = "owner-write-b@zirocraft.test";
    private static final String EMAIL_KASIR_A = "kasir-write-a@zirocraft.test";

    // Upload tidak boleh menulis file sungguhan ke folder project saat test.
    @MockitoBean
    private FileUploadService fileUploadService;

    private Long storeA;
    private Long storeB;
    private Long categoryA;
    private Long categoryB;
    private Long itemA;

    @BeforeEach
    void seedStoresWithCatalog() {
        when(fileUploadService.uploadFile(any())).thenReturn("/uploads/test.png");

        storeA = insertStore(insertTenant(), "Toko Tulis A");
        storeB = insertStore(insertTenant(), "Toko Tulis B");

        insertMembership(storeA, insertUser(EMAIL_OWNER_A, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");
        insertMembership(storeA, insertUser(EMAIL_KASIR_A, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        insertMembership(storeB, insertUser(EMAIL_OWNER_B, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");

        categoryA = insertCategory(storeA, "Minuman A");
        categoryB = insertCategory(storeB, "Minuman B");
        itemA = insertItem(storeA, categoryA, "Kopi A");
    }

    @Test
    void ownerCreatesCategoryInOwnStore() throws Exception {
        Session owner = loginToStore(EMAIL_OWNER_A, storeA);

        MvcResult r = createCategory(owner.access(),
                "{\"name\":\"Camilan\",\"description\":\"Snack\",\"bgColor\":\"#0dcaf0\"}");

        assertThat(status(r)).isEqualTo(201);
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_category WHERE store_id = ? AND name = 'Camilan'", Integer.class, storeA);
        assertThat(count).isEqualTo(1);
    }

    @Test
    void ownerCreatesItemInOwnCategory() throws Exception {
        Session owner = loginToStore(EMAIL_OWNER_A, storeA);

        MvcResult r = createItem(owner.access(),
                "{\"name\":\"Teh A\",\"price\":12000,\"categoryId\":\"" + externalIdOf("tbl_category", categoryA) + "\",\"stock\":5}");

        assertThat(status(r)).isEqualTo(201);
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_items WHERE store_id = ? AND name = 'Teh A'", Integer.class, storeA);
        assertThat(count).isEqualTo(1);
    }

    @Test
    void itemCannotBeCreatedInAnotherStoresCategory() throws Exception {
        Session owner = loginToStore(EMAIL_OWNER_A, storeA);

        MvcResult r = createItem(owner.access(),
                "{\"name\":\"Teh Bocor\",\"price\":12000,\"categoryId\":\"" + externalIdOf("tbl_category", categoryB) + "\",\"stock\":5}");

        assertThat(status(r)).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("Kategori tidak valid atau sudah dihapus");
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_items WHERE name = 'Teh Bocor'", Integer.class);
        assertThat(count).isEqualTo(0);
    }

    @Test
    void stockAdjustmentWritesLedgerForOwnStore() throws Exception {
        Session owner = loginToStore(EMAIL_OWNER_A, storeA);

        MvcResult r = updateItem(owner.access(), externalIdOf("tbl_items", itemA),
                "{\"name\":\"Kopi A\",\"price\":15000,\"categoryId\":\"" + externalIdOf("tbl_category", categoryA) + "\",\"stock\":20}");

        assertThat(status(r)).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT stock FROM tbl_items WHERE id = ?", BigDecimal.class, itemA))
                .isEqualByComparingTo("20");
        Integer ledger = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_stock_ledger WHERE store_id = ? AND item_id = ? AND transaction_type = 'ADJUSTMENT'",
                Integer.class, storeA, itemA);
        assertThat(ledger).isEqualTo(1);
    }

    @Test
    void checkoutWritesStockLedgerForOwnStore() throws Exception {
        Session kasir = loginToStore(EMAIL_KASIR_A, storeA);
        postAs(kasir.access(), "/shifts/open", Map.of("openingBalance", "100000"));
        Long shiftId = jdbc.queryForObject("SELECT id FROM tbl_shifts WHERE store_id = ?", Long.class, storeA);

        MvcResult checkout = checkoutAs(kasir.access(), shiftId, Map.of(
                "totalAmount", "30000",
                "paymentType", "CASH",
                "items", List.of(Map.of("itemId", externalIdOf("tbl_items", itemA),
                        "name", "Kopi A", "price", "15000", "qty", 2))));

        assertThat(status(checkout)).isEqualTo(200);
        Integer ledger = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_stock_ledger WHERE store_id = ? AND item_id = ? AND transaction_type = 'OUT'",
                Integer.class, storeA, itemA);
        assertThat(ledger).isEqualTo(1);
    }

    @Test
    void ownerDeletesOwnCategoryWithoutItems() throws Exception {
        Session owner = loginToStore(EMAIL_OWNER_A, storeA);
        Long emptyCategory = insertCategory(storeA, "Kosong");

        MvcResult r = deleteAs(owner.access(), "/admin/categories/" + externalIdOf("tbl_category", emptyCategory));

        assertThat(status(r)).isEqualTo(204);
    }

    private String externalIdOf(String table, Long id) {
        return jdbc.queryForObject("SELECT external_id FROM " + table + " WHERE id = ?", String.class, id);
    }

    private MvcResult createCategory(String token, String json) throws Exception {
        String path = "/admin/categories";
        return mvc.perform(multipart(path)
                .file(new MockMultipartFile("category", "", MediaType.APPLICATION_JSON_VALUE,
                        json.getBytes(StandardCharsets.UTF_8)))
                .file(new MockMultipartFile("file", "gambar.png", "image/png", new byte[]{1, 2, 3}))
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private MvcResult createItem(String token, String json) throws Exception {
        String path = "/admin/items";
        return mvc.perform(multipart(path)
                .file(new MockMultipartFile("item", "", MediaType.APPLICATION_JSON_VALUE,
                        json.getBytes(StandardCharsets.UTF_8)))
                .file(new MockMultipartFile("file", "gambar.png", "image/png", new byte[]{1, 2, 3}))
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private MvcResult updateItem(String token, String itemExternalId, String json) throws Exception {
        String path = "/admin/items/" + itemExternalId;
        return mvc.perform(multipart(HttpMethod.PUT, path)
                .file(new MockMultipartFile("item", "", MediaType.APPLICATION_JSON_VALUE,
                        json.getBytes(StandardCharsets.UTF_8)))
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private MvcResult deleteAs(String token, String path) throws Exception {
        return mvc.perform(delete(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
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
}