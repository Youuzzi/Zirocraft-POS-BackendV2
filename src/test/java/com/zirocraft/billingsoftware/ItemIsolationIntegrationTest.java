package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class ItemIsolationIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_A = "kasir-a@zirocraft.test";
    private static final String EMAIL_B = "kasir-b@zirocraft.test";

    private Long storeA;
    private Long storeB;
    private Long itemA;

    @BeforeEach
    void seedTwoStoresWithItems() {
        storeA = insertStore(insertTenant(), "Toko A");
        storeB = insertStore(insertTenant(), "Toko B");

        insertMembership(storeA, insertUser(EMAIL_A, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");
        insertMembership(storeB, insertUser(EMAIL_B, PASSWORD, "ACTIVE"), "ROLE_KASIR", "ACTIVE");

        itemA = insertItem(storeA, insertCategory(storeA, "Kategori A"), "Produk Rahasia A");
        insertItem(storeB, insertCategory(storeB, "Kategori B"), "Produk Rahasia B");
    }

    @Test
    void storeASeesOnlyItemsOfStoreA() throws Exception {
        Session session = loginToStore(EMAIL_A, storeA);

        MvcResult result = getWithBearer("/items", session.access());

        assertThat(status(result)).isEqualTo(200);
        assertThat(result.getResponse().getContentAsString())
                .contains("Produk Rahasia A")
                .doesNotContain("Produk Rahasia B");
    }

    @Test
    void storeBSeesOnlyItemsOfStoreB() throws Exception {
        Session session = loginToStore(EMAIL_B, storeB);

        MvcResult result = getWithBearer("/items", session.access());

        assertThat(status(result)).isEqualTo(200);
        assertThat(result.getResponse().getContentAsString())
                .contains("Produk Rahasia B")
                .doesNotContain("Produk Rahasia A");
    }

    @Test
    void softDeletedItemIsNotListed() throws Exception {
        Session session = loginToStore(EMAIL_A, storeA);

        jdbc.update("UPDATE tbl_items SET deleted_at = ? WHERE id = ?", System.currentTimeMillis(), itemA);

        MvcResult result = getWithBearer("/items", session.access());

        assertThat(status(result)).isEqualTo(200);
        assertThat(result.getResponse().getContentAsString()).doesNotContain("Produk Rahasia A");
    }
}