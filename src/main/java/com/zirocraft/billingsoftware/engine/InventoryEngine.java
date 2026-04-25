package com.zirocraft.billingsoftware.engine;

import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryEngine {

    private final ItemRepository itemRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;
    private final StockLedgerRepository stockLedgerRepository;

    @Transactional
    public void processStockMutation(ItemEntity item, int absoluteQty, String refNo, String actor, String type) {
        int qty = Math.abs(absoluteQty);
        boolean isDeduction = type.contains("SALE") || type.contains("ADD");

        List<RecipeEntity> recipes = recipeRepository.findByItem(item);

        if (!recipes.isEmpty()) {
            // MODE BOM: Potong/Kembalikan Bahan Baku
            for (RecipeEntity recipe : recipes) {
                IngredientEntity ing = recipe.getIngredient();
                BigDecimal need = recipe.getQuantityRequired().multiply(new BigDecimal(qty));

                BigDecimal bB = ing.getStockQuantity();
                BigDecimal bA = isDeduction ? bB.subtract(need) : bB.add(need);

                if (isDeduction && bA.compareTo(BigDecimal.ZERO) < 0) {
                    throw new RuntimeException("Bahan Baku '" + ing.getName() + "' habis!");
                }

                ing.setStockQuantity(bA);
                ingredientRepository.save(ing);

                recordLedger(null, "[BOM] " + ing.getName(), type, isDeduction ? need.negate() : need, bB, bA, refNo, actor);
            }
        } else {
            // MODE RETAIL: Fallback ke logika asli Bapak
            int bB = item.getStock();
            int bA = isDeduction ? bB - qty : bB + qty;

            if (isDeduction && bA < 0) throw new RuntimeException("Stok produk '" + item.getName() + "' habis!");

            item.setStock(bA);
            itemRepository.save(item);

            recordLedger(item.getItemId(), item.getName(), type, new BigDecimal(isDeduction ? -qty : qty), new BigDecimal(bB), new BigDecimal(bA), refNo, actor);
        }
    }

    private void recordLedger(String itemId, String itemName, String type, BigDecimal change, BigDecimal bB, BigDecimal bA, String ref, String actor) {
        stockLedgerRepository.save(StockLedgerEntity.builder()
                .itemId(itemId).itemName(itemName).transactionType(type)
                .quantityChange(change).balanceBefore(bB).balanceAfter(bA)
                .referenceNo(ref).createdBy(actor).build());
    }
}