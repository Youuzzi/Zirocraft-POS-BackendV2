package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.CategoryEntity;
import com.zirocraft.billingsoftware.entity.ItemEntity;
import com.zirocraft.billingsoftware.entity.StockLedgerEntity;
import com.zirocraft.billingsoftware.io.ItemRequest;
import com.zirocraft.billingsoftware.io.ItemResponse;
import com.zirocraft.billingsoftware.repository.CategoryRepository;
import com.zirocraft.billingsoftware.repository.ItemRepository;
import com.zirocraft.billingsoftware.repository.StockLedgerRepository;
import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.service.ItemService;
import com.zirocraft.billingsoftware.util.SanitizerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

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

    @Override
    @Transactional
    public ItemResponse add(ItemRequest request, MultipartFile file) {
        log.info("[ZIRO-LOG] Adding new item: {}", request.getName());

        String imgUrl = fileUploadService.uploadFile(file);
        String cleanName = sanitizer.cleanTextOnly(request.getName());
        String cleanDesc = sanitizer.cleanTextOnly(request.getDescription());

        CategoryEntity existingCategory = categoryRepository.findByCategoryId(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Kategori tidak ditemukan"));

        ItemEntity newItem = ItemEntity.builder()
                .name(cleanName)
                .price(request.getPrice())
                .description(cleanDesc)
                .category(existingCategory)
                .imgUrl(imgUrl)
                .stock(request.getStock())
                .build();

        ItemEntity savedItem = itemRepository.save(newItem);

        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        auditService.log(actor, "CREATE_ITEM", cleanName, "Initial Stock: " + request.getStock(), "SERVER");

        return convertToResponse(savedItem);
    }

    @Override
    public List<ItemResponse> fetchItems() {
        return itemRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ItemResponse update(String itemId, ItemRequest request, MultipartFile file) {
        ItemEntity existingItem = itemRepository.findByItemId(itemId)
                .orElseThrow(() -> new RuntimeException("Menu tidak ditemukan!"));

        String actor = SecurityContextHolder.getContext().getAuthentication().getName();

        // 1. STOCK ADJUSTMENT LOGIC (DIPERBAIKI UNTUK BIGDECIMAL)
        if (!existingItem.getStock().equals(request.getStock())) {
            log.info("[ZIRO-LOG] Stock adjustment for {}: {} -> {}", existingItem.getName(), existingItem.getStock(), request.getStock());

            // Perhitungan Delta
            int delta = request.getStock() - existingItem.getStock();

            // FIX: Bungkus nilai Integer ke dalam BigDecimal agar sinkron dengan Entity StockLedger
            stockLedgerRepository.save(StockLedgerEntity.builder()
                    .itemId(existingItem.getItemId())
                    .itemName(existingItem.getName())
                    .transactionType("ADJUSTMENT")
                    .quantityChange(new BigDecimal(delta)) // <--- KONVERSI DI SINI
                    .balanceBefore(new BigDecimal(existingItem.getStock())) // <--- KONVERSI DI SINI
                    .balanceAfter(new BigDecimal(request.getStock())) // <--- KONVERSI DI SINI
                    .referenceNo("MANUAL_UPDATE")
                    .createdBy(actor)
                    .build());
        }

        // 2. Data Sanitization & Update
        existingItem.setName(sanitizer.cleanTextOnly(request.getName()));
        existingItem.setPrice(request.getPrice());
        existingItem.setDescription(sanitizer.cleanTextOnly(request.getDescription()));
        existingItem.setStock(request.getStock());

        CategoryEntity category = categoryRepository.findByCategoryId(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Kategori tidak valid!"));
        existingItem.setCategory(category);

        if (file != null && !file.isEmpty()) {
            fileUploadService.deleteFile(existingItem.getImgUrl());
            existingItem.setImgUrl(fileUploadService.uploadFile(file));
        }

        ItemEntity updatedItem = itemRepository.save(existingItem);
        auditService.log(actor, "UPDATE_ITEM", updatedItem.getName(), "Price/Stock Updated", "DASHBOARD");

        return convertToResponse(updatedItem);
    }

    @Override
    @Transactional
    public void deleteItem(String itemId) {
        ItemEntity item = itemRepository.findByItemId(itemId)
                .orElseThrow(() -> new RuntimeException("Menu tidak ditemukan"));

        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        String itemName = item.getName();

        fileUploadService.deleteFile(item.getImgUrl());
        itemRepository.delete(item);

        auditService.log(actor, "DELETE_ITEM", itemName, "Item deleted permanently", "SERVER");
    }

    private ItemResponse convertToResponse(ItemEntity entity) {
        return ItemResponse.builder()
                .itemId(entity.getItemId())
                .name(entity.getName())
                .price(entity.getPrice())
                .description(entity.getDescription())
                .imgUrl(entity.getImgUrl())
                .stock(entity.getStock())
                .categoryId(entity.getCategory().getCategoryId())
                .categoryName(entity.getCategory().getName())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdateAt())
                .build();
    }
}