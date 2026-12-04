package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.CategoryEntity;
import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.CategoryRepository;
import com.zirocraft.billingsoftware.repository.ItemRepository;
import com.zirocraft.billingsoftware.service.CategoryService;
import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.util.SanitizerUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private static final ZoneId JKT_ZONE = ZoneId.of("Asia/Jakarta");

    private final CategoryRepository categoryRepository;
    private final FileUploadService fileUploadService;
    private final ItemRepository itemRepository;
    private final SanitizerUtil sanitizer;

    @Override
    @Transactional
    public CategoryResponse add(CategoryRequest request, MultipartFile file) {
        Long storeId = StoreContext.getStoreId();
        String imgUrl = fileUploadService.uploadFile(file);
        UploadFileTransactionLifecycle.deleteOnRollback(fileUploadService, imgUrl);

        CategoryEntity newCategory = CategoryEntity.builder()
                .storeId(storeId)
                .name(sanitizer.cleanTextOnly(request.getName()))
                .description(sanitizer.cleanTextOnly(request.getDescription()))
                .bgColor(request.getBgColor())
                .imgUrl(imgUrl)
                .build();

        return convertToResponse(categoryRepository.save(newCategory));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> read() {
        Long storeId = StoreContext.getStoreId();

        return categoryRepository.findAllWithItemCountByStoreId(storeId).stream()
                .map(result -> {
                    CategoryEntity category = (CategoryEntity) result[0];
                    Long count = (Long) result[1];

                    CategoryResponse resp = convertToResponse(category);
                    resp.setItems(count.intValue());
                    return resp;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(String categoryId) {
        Long storeId = StoreContext.getStoreId();

        CategoryEntity existingCategory = categoryRepository
                .findByStoreIdAndExternalIdAndDeletedAt(storeId, categoryId, 0L)
                .orElseThrow(() -> new BusinessException("Category not found"));

        categoryRepository.delete(existingCategory);
        if (existingCategory.getImgUrl() != null) {
            UploadFileTransactionLifecycle.deleteAfterCommit(fileUploadService, existingCategory.getImgUrl());
        }
    }

    private CategoryResponse convertToResponse(CategoryEntity category) {
        long itemsCount = itemRepository.countByStoreIdAndCategoryIdAndDeletedAt(
                category.getStoreId(), category.getId(), 0L);

        DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        String createdAtStr = category.getCreatedAt() != null
                ? Instant.ofEpochMilli(category.getCreatedAt()).atZone(JKT_ZONE).toLocalDateTime().format(dtf)
                : null;
        String updatedAtStr = category.getUpdatedAt() != null
                ? Instant.ofEpochMilli(category.getUpdatedAt()).atZone(JKT_ZONE).toLocalDateTime().format(dtf)
                : null;

        return CategoryResponse.builder()
                .categoryId(category.getExternalId())
                .name(category.getName())
                .description(category.getDescription())
                .bgColor(category.getBgColor())
                .imgUrl(category.getImgUrl())
                .createdAt(createdAtStr)
                .updatedAt(updatedAtStr)
                .items(Math.toIntExact(itemsCount))
                .build();
    }
}