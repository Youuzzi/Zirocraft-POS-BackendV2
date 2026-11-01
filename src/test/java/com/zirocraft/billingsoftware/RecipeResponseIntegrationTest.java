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

@SpringBootTest
@AutoConfigureMockMvc
class RecipeResponseIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL_OWNER_A = "owner-recipe-a@zirocraft.test";

    private Long storeA;
    private Long storeB;
    private Long kopiA;
    private Long bijiA;
    private Long gulaB;

    @BeforeEach
    void seedTwoStores() {
        storeA = insertStore(insertTenant(), "Toko Resep A");
        storeB = insertStore(insertTenant(), "Toko Resep B");

        insertMembership(storeA, insertUser(EMAIL_OWNER_A, PASSWORD, "ACTIVE"), "ROLE_OWNER", "ACTIVE");

        Long catA = insertCategory(storeA, "Minuman A");
        Long catB = insertCategory(storeB, "Bahan B");
        kopiA = insertItem(storeA, catA, "Kopi");
        bijiA = insertItem(storeA, catA, "Biji Kopi");
        gulaB = insertItem(storeB, catB, "Gula Rahasia B");
    }

    @Test
    void saveRecipeThenReadItReturnsOk() throws Exception {
        Session owner = loginToStore(EMAIL_OWNER_A, storeA);
        String kopiExt = externalIdOf("tbl_items", kopiA);
        String bijiExt = externalIdOf("tbl_items", bijiA);

        MvcResult save = postAs(owner.access(), "/admin/recipes", Map.of(
                "itemId", kopiExt,
                "ingredients", List.of(Map.of(
                        "ingredientItemId", bijiExt,
                        "quantityRequired", "18",
                        "unit", "gr"))));
        assertThat(status(save)).isEqualTo(200);

        MvcResult read = getAs(owner.access(), "/admin/recipes/item/" + kopiExt);
        assertThat(status(read)).isEqualTo(200);
        assertThat(read.getResponse().getContentAsString())
                .contains("Biji Kopi")
                .contains("\"unit\":\"gr\"");
    }

    @Test
    void ingredientOfAnotherStoreIsRejectedAndNothingIsSaved() throws Exception {
        Session owner = loginToStore(EMAIL_OWNER_A, storeA);
        String kopiExt = externalIdOf("tbl_items", kopiA);
        String gulaExtB = externalIdOf("tbl_items", gulaB);

        MvcResult save = postAs(owner.access(), "/admin/recipes", Map.of(
                "itemId", kopiExt,
                "ingredients", List.of(Map.of(
                        "ingredientItemId", gulaExtB,
                        "quantityRequired", "5",
                        "unit", "gr"))));

        assertThat(status(save)).isNotEqualTo(200);
        assertThat(countRecipes(storeA)).isEqualTo(0);
    }

    private String externalIdOf(String table, Long id) {
        return jdbc.queryForObject("SELECT external_id FROM " + table + " WHERE id = ?", String.class, id);
    }

    private Integer countRecipes(Long storeId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM tbl_recipes WHERE store_id = ?", Integer.class, storeId);
    }

    private MvcResult postAs(String token, String path, Object body) throws Exception {
        return mvc.perform(post(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn();
    }

    private MvcResult getAs(String token, String path) throws Exception {
        return mvc.perform(get(path)
                .servletPath(path)
                .header("Authorization", "Bearer " + token)).andReturn();
    }
}