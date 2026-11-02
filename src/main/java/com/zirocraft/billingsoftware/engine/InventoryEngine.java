package com.zirocraft.billingsoftware.engine;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.entity.enums.TransactionType;
import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryEngine {

    private final ItemRepository itemRepository;
    private final RecipeRepository recipeRepository;
    private final StockLedgerRepository stockLedgerRepository;
    private final UserRepository userRepository;

    // Mutasi stok dengan batas tenant, pessimistic locking, dan ledger.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void processStockMutation(
            ItemEntity incomingItem,
            int absoluteQty,
            String refNo,
            String email,
            String type
    ) {
        Long storeId = StoreContext.getStoreId();

        if (incomingItem == null
                || incomingItem.getStoreId() == null
                || !storeId.equals(incomingItem.getStoreId())) {
            throw new IllegalStateException(
                    "Item tidak termasuk dalam toko aktif."
            );
        }

        BigDecimal qtyToProcess =
                BigDecimal.valueOf(Math.abs(absoluteQty));

        boolean isDeduction =
                type.equals("SALE") || type.equals("SALE_UPDATE_ADD");

        TransactionType trxType = isDeduction
                ? TransactionType.OUT
                : TransactionType.IN;

        UserEntity actor = userRepository
                .findByStoreIdAndEmailAndDeletedAt(storeId, email, 0L)
                .orElse(null);

        List<RecipeEntity> recipes =
                recipeRepository.findByStoreIdAndItem(storeId, incomingItem);

        if (!recipes.isEmpty()) {
            for (RecipeEntity recipe : recipes) {

                ItemEntity ingredient = itemRepository
                        .findByStoreIdAndExternalIdForUpdate(
                                storeId,
                                recipe.getIngredientItem().getExternalId()
                        )
                        .orElseThrow(() -> new BusinessException(
                                "Bahan baku tidak ditemukan di toko aktif."
                        ));

                BigDecimal totalNeed = recipe.getQuantityRequired()
                        .multiply(qtyToProcess)
                        .setScale(4, RoundingMode.HALF_UP);

                BigDecimal balanceBefore =
                        ingredient.getStock() != null
                                ? ingredient.getStock()
                                : BigDecimal.ZERO;

                BigDecimal balanceAfter = isDeduction
                        ? balanceBefore.subtract(totalNeed)
                        : balanceBefore.add(totalNeed);

                if (isDeduction
                        && balanceAfter.compareTo(BigDecimal.ZERO) < 0) {
                    throw new BusinessException(
                            "Gagal: Bahan baku '"
                                    + ingredient.getName()
                                    + "' tidak cukup!"
                    );
                }

                ingredient.setStock(balanceAfter);
                itemRepository.save(ingredient);

                stockLedgerRepository.save(
                        StockLedgerEntity.builder()
                                .storeId(storeId)
                                .item(ingredient)
                                .transactionType(trxType)
                                .quantityChange(
                                        isDeduction
                                                ? totalNeed.negate()
                                                : totalNeed
                                )
                                .balanceBefore(balanceBefore)
                                .balanceAfter(balanceAfter)
                                .referenceNo(refNo)
                                .notes("[BOM] " + ingredient.getName())
                                .createdBy(actor)
                                .build()
                );
            }
        } else {
            ItemEntity lockedItem = itemRepository
                    .findByStoreIdAndExternalIdForUpdate(
                            storeId,
                            incomingItem.getExternalId()
                    )
                    .orElseThrow(() -> new BusinessException(
                            "Produk tidak ditemukan di toko aktif."
                    ));

            BigDecimal balanceBefore =
                    lockedItem.getStock() != null
                            ? lockedItem.getStock()
                            : BigDecimal.ZERO;

            BigDecimal balanceAfter = isDeduction
                    ? balanceBefore.subtract(qtyToProcess)
                    : balanceBefore.add(qtyToProcess);

            if (isDeduction
                    && balanceAfter.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(
                        "Gagal: Stok '"
                                + lockedItem.getName()
                                + "' habis!"
                );
            }

            lockedItem.setStock(balanceAfter);
            itemRepository.save(lockedItem);

            stockLedgerRepository.save(
                    StockLedgerEntity.builder()
                            .storeId(storeId)
                            .item(lockedItem)
                            .transactionType(trxType)
                            .quantityChange(
                                    isDeduction
                                            ? qtyToProcess.negate()
                                            : qtyToProcess
                            )
                            .balanceBefore(balanceBefore)
                            .balanceAfter(balanceAfter)
                            .referenceNo(refNo)
                            .notes(lockedItem.getName())
                            .createdBy(actor)
                            .build()
            );
        }
    }
}