package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.*;
import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.service.ItemService;
import com.zirocraft.billingsoftware.util.SanitizerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.zirocraft.billingsoftware.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final FileUploadService fileUploadService;
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final SanitizerUtil sanitizer;
    private final AuditServiceImpl auditService;
    private final StockLedgerRepository stockLedgerRepository;
    private final UserRepository userRepository;

    private static final String JKT_ZONE = "Asia/Jakarta";

    @Override
    @Transactional
    public ItemResponse add(ItemRequest request, MultipartFile file) {
        Long storeId = StoreContext.getStoreId();

        CategoryEntity category = categoryRepository
                .findByStoreIdAndExternalIdAndDeletedAt(storeId, request.getCategoryId(), 0L)
                .orElseThrow(() -> new BusinessException("Kategori tidak valid atau sudah dihapus"));

        String cleanName = sanitizer.cleanTextOnly(request.getName());
        String imgUrl = fileUploadService.uploadFile(file);
        UploadFileTransactionLifecycle.deleteOnRollback(fileUploadService, imgUrl);

        String finalSku = (request.getSku() != null && !request.getSku().isBlank())
                ? request.getSku().trim().toUpperCase()
                : "ITM-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();

        ItemEntity newItem = ItemEntity.builder()
                .storeId(storeId)
                .sku(finalSku)
                .barcode(request.getBarcode())
                .name(cleanName)
                .price(request.getPrice())
                .description(sanitizer.cleanTextOnly(request.getDescription()))
                .category(category)
                .imgUrl(imgUrl)
                .stock(new BigDecimal(request.getStock()))
                .build();

        ItemEntity savedItem = itemRepository.save(newItem);

        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        auditService.log(actor, "CREATE_ITEM", cleanName, "Stok Awal: " + request.getStock(), "SERVER");

        return convertToResponse(savedItem);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<ItemResponse> fetchItems(int page, int size) {
        Long storeId = StoreContext.getStoreId();
        Pageable pageable = PageRequest.of(page, size);
        Page<ItemEntity> itemPage = itemRepository.findByStoreIdAndDeletedAt(storeId, 0L, pageable);
        return PaginatedResponse.from(itemPage.map(this::convertToResponse));
    }

    @Override
    @Transactional
    public ItemResponse update(String itemId, ItemRequest request, MultipartFile file) {
        Long storeId = StoreContext.getStoreId();

        ItemEntity item = itemRepository.findByStoreIdAndExternalIdAndDeletedAt(storeId, itemId, 0L)
                .orElseThrow(() -> new BusinessException("Produk tidak ditemukan!"));

        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity actorUser = userRepository.findByStoreIdAndEmailAndDeletedAt(storeId, actor, 0L).orElse(null);

        BigDecimal oldStock = item.getStock() != null ? item.getStock() : BigDecimal.ZERO;
        BigDecimal newStock = new BigDecimal(request.getStock());

        if (oldStock.compareTo(newStock) != 0) {
            BigDecimal delta = newStock.subtract(oldStock);
            stockLedgerRepository.save(StockLedgerEntity.builder()
                    .storeId(storeId)
                    .item(item)
                    .transactionType(TransactionType.ADJUSTMENT)
                    .quantityChange(delta)
                    .balanceBefore(oldStock)
                    .balanceAfter(newStock)
                    .referenceNo("MANUAL_UPDATE")
                    .createdBy(actorUser)
                    .build());
            item.setStock(newStock);
        }

        item.setName(sanitizer.cleanTextOnly(request.getName()));
        item.setPrice(request.getPrice());
        item.setDescription(sanitizer.cleanTextOnly(request.getDescription()));
        item.setSku(request.getSku());
        item.setBarcode(request.getBarcode());

        String previousImageUrl = item.getImgUrl();
        boolean imageReplaced = file != null && !file.isEmpty();
        if (imageReplaced) {
            String replacementImageUrl = fileUploadService.uploadFile(file);
            UploadFileTransactionLifecycle.deleteOnRollback(fileUploadService, replacementImageUrl);
            item.setImgUrl(replacementImageUrl);
        }

        ItemEntity savedItem = itemRepository.save(item);
        if (imageReplaced && previousImageUrl != null && !previousImageUrl.equals(savedItem.getImgUrl())) {
            UploadFileTransactionLifecycle.deleteAfterCommit(fileUploadService, previousImageUrl);
        }
        return convertToResponse(savedItem);
    }

    @Override
    @Transactional
    public void deleteItem(String itemId) {
        Long storeId = StoreContext.getStoreId();

        ItemEntity item = itemRepository.findByStoreIdAndExternalIdAndDeletedAt(storeId, itemId, 0L)
                .orElseThrow(() -> new BusinessException("Produk tidak ditemukan"));

        item.setDeletedAt(System.currentTimeMillis());
        itemRepository.save(item);

        auditService.log(SecurityContextHolder.getContext().getAuthentication().getName(),
                "DELETE_ITEM", item.getName(), "Soft delete dilakukan", "SERVER");
    }

    private ItemResponse convertToResponse(ItemEntity entity) {
        DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        ZoneId zone = ZoneId.of(JKT_ZONE);

        String createdAt = Instant.ofEpochMilli(entity.getCreatedAt()).atZone(zone).toLocalDateTime().format(dtf);
        String updatedAt = entity.getUpdatedAt() != null
                ? Instant.ofEpochMilli(entity.getUpdatedAt()).atZone(zone).toLocalDateTime().format(dtf)
                : null;

        return ItemResponse.builder()
                .itemId(entity.getExternalId())
                .sku(entity.getSku())
                .barcode(entity.getBarcode())
                .name(entity.getName())
                .price(entity.getPrice())
                .stock(entity.getStock() != null ? entity.getStock().intValue() : 0)
                .description(entity.getDescription())
                .imageUrl(entity.getImgUrl())
                .categoryId(entity.getCategory().getExternalId())
                .categoryName(entity.getCategory().getName())
                .status((entity.getStock() != null && entity.getStock().compareTo(BigDecimal.ZERO) > 0)
                        ? "AVAILABLE" : "OUT_OF_STOCK")
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }
}