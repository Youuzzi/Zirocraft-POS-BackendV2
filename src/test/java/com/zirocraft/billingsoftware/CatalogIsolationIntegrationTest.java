package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogIsolationIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_KASIR_A = "kasir-cat-a@zirocraft.test";
    private static final String EMAIL_OWNER_A = "owner-cat-a@zirocraft.test";
    private static final String EMAIL_OWNER_B = "owner-cat-b@zirocraft.test";

    private Long storeA;
    private Long storeB;
    private Long categoryB;
    private Long itemB;

    @BeforeEach
    void seedTwoStoresWithCatalog() {
        storeA = insertStore(insertTenant(), "Toko A");
        storeB = insertStore(insertTenant(), "Toko B");

        insertMembership(storeA, insertUser(EMAIL_KASIR_A, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        insertMembership(storeA, insertUser(EMAIL_OWNER_A, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");
        insertMembership(storeB, insertUser(EMAIL_OWNER_B, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");

        insertCategory(storeA, "Kategori A");
        categoryB = insertCategory(storeB, "Kategori B");
        itemB = insertItem(storeB, categoryB, "Produk Milik B");
    }

    @Test
    void categoryListOnlyContainsStoreACategories() throws Exception {
        Session kasirA = loginToStore(EMAIL_KASIR_A, storeA);

        MvcResult result = getWithBearer("/categories", kasirA.access());

        assertThat(status(result)).isEqualTo(200);
        assertThat(result.getResponse().getContentAsString())
                .contains("Kategori A")
                .doesNotContain("Kategori B");
    }

    @Test
    void ownerCannotDeleteCategoryOfAnotherStore() throws Exception {
        Session ownerA = loginToStore(EMAIL_OWNER_A, storeA);
        String externalIdB = jdbc.queryForObject(
                "SELECT external_id FROM tbl_category WHERE id = ?", String.class, categoryB);

        MvcResult result = deleteAs(ownerA.access(), "/admin/categories/" + externalIdB);

        assertThat(status(result)).isEqualTo(404);
        assertThat(countActiveCategory(categoryB)).isEqualTo(1);
    }

    @Test
    void ownerCannotDeleteItemOfAnotherStore() throws Exception {
        Session ownerA = loginToStore(EMAIL_OWNER_A, storeA);
        String externalIdItemB = jdbc.queryForObject(
                "SELECT external_id FROM tbl_items WHERE id = ?", String.class, itemB);

        MvcResult result = deleteAs(ownerA.access(), "/admin/items/" + externalIdItemB);

        assertThat(status(result)).isNotEqualTo(204);
        assertThat(countActiveItem(itemB)).isEqualTo(1);
    }

    private MvcResult deleteAs(String token, String path) throws Exception {
        return mvc.perform(delete(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
    }

    private Integer countActiveCategory(Long id) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_category WHERE id = ? AND deleted_at = 0", Integer.class, id);
    }

    private Integer countActiveItem(Long id) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM tbl_items WHERE id = ? AND deleted_at = 0", Integer.class, id);
    }
}