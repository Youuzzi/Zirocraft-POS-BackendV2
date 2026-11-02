package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.ItemEntity;
import com.zirocraft.billingsoftware.entity.RecipeEntity;
import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.io.RecipeLineResponse;
import com.zirocraft.billingsoftware.io.RecipeMapRequest;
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
    public void saveRecipeMap(String itemId, List<RecipeMapRequest.Line> lines, String actorEmail) {
        Long storeId = StoreContext.getStoreId();

        ItemEntity item = itemRepository.findByStoreIdAndExternalIdAndDeletedAt(storeId, itemId, 0L)
                .orElseThrow(() -> new BusinessException("Produk utama tidak ditemukan"));

        log.info("[ZIRO-LOG] Updating BOM for product: {}", item.getName());

        recipeRepository.deleteByItem(item);

        for (RecipeMapRequest.Line line : lines) {
            ItemEntity ingredient = itemRepository
                    .findByStoreIdAndExternalIdAndDeletedAt(storeId, line.getIngredientItemId(), 0L)
                    .orElseThrow(() -> new BusinessException("Bahan baku tidak ditemukan di toko ini"));

            recipeRepository.save(RecipeEntity.builder()
                    .storeId(storeId)
                    .item(item)
                    .ingredientItem(ingredient)
                    .quantityRequired(line.getQuantityRequired())
                    .unit(line.getUnit())
                    .build());
        }

        auditService.log(actorEmail, "BOM_UPDATE", item.getName(),
                "Mapping " + lines.size() + " bahan.", "DASHBOARD");
    }

    @Transactional(readOnly = true)
    public List<RecipeLineResponse> getRecipeByItem(String itemId) {
        Long storeId = StoreContext.getStoreId();

        ItemEntity item = itemRepository.findByStoreIdAndExternalIdAndDeletedAt(storeId, itemId, 0L)
                .orElseThrow(() -> new BusinessException("Produk tidak ditemukan"));

        return recipeRepository.findByStoreIdAndItem(storeId, item).stream()
                .map(r -> RecipeLineResponse.builder()
                        .ingredientItemId(r.getIngredientItem().getExternalId())
                        .ingredientName(r.getIngredientItem().getName())
                        .quantityRequired(r.getQuantityRequired())
                        .unit(r.getUnit())
                        .build())
                .toList();
    }
}