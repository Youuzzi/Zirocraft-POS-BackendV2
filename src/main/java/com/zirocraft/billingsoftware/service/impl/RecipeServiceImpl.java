package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.ItemEntity;
import com.zirocraft.billingsoftware.entity.RecipeEntity;
import com.zirocraft.billingsoftware.repository.ItemRepository;
import com.zirocraft.billingsoftware.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecipeServiceImpl {

    private final RecipeRepository recipeRepository;
    private final ItemRepository itemRepository;
    private final AuditServiceImpl auditService;

    @Transactional
    public void saveRecipeMap(String itemId, List<RecipeEntity> newRecipes, String actorEmail) {
        ItemEntity item = itemRepository.findByExternalIdAndDeletedAt(itemId, 0L)
                .orElseThrow(() -> new RuntimeException("Produk utama tidak ditemukan"));

        log.info("[ZIRO-LOG] Updating BOM Map for Product: {}", item.getName());

        recipeRepository.deleteByItem(item);

        for (RecipeEntity recipe : newRecipes) {
            // Frontend mengirim object IngredientItem yang isinya id bahan baku
            String ingId = recipe.getIngredientItem().getExternalId();
            ItemEntity ingredient = itemRepository.findByExternalIdAndDeletedAt(ingId, 0L)
                    .orElseThrow(() -> new RuntimeException("Bahan baku tidak ditemukan"));

            recipe.setItem(item);
            recipe.setIngredientItem(ingredient);
            recipeRepository.save(recipe);
        }

        auditService.log(actorEmail, "BOM_UPDATE", item.getName(),
                "Mapping " + newRecipes.size() + " ingredients.", "DASHBOARD");
    }

    public List<RecipeEntity> getRecipeByItem(String itemId) {
        ItemEntity item = itemRepository.findByExternalIdAndDeletedAt(itemId, 0L)
                .orElseThrow(() -> new RuntimeException("Produk tidak ditemukan"));

        return recipeRepository.findByItem(item);
    }
}