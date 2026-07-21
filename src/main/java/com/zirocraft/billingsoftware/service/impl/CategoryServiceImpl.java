package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.CategoryEntity;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.CategoryRepository;
import com.zirocraft.billingsoftware.repository.ItemRepository;
import com.zirocraft.billingsoftware.service.CategoryService;
import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.util.SanitizerUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.stream.Collectors;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final FileUploadService fileUploadService;
    private final ItemRepository itemRepository;
    private final SanitizerUtil sanitizer;

    @Override
    public CategoryResponse add(CategoryRequest request, MultipartFile file) {
        String imgUrl = fileUploadService.uploadFile(file);
        CategoryEntity newCategory = CategoryEntity.builder()
                // .categoryId() DIHAPUS - external_id digenerate otomatis di BaseTenantEntity
                .name(sanitizer.cleanTextOnly(request.getName()))
                .description(sanitizer.cleanTextOnly(request.getDescription()))
                .bgColor(request.getBgColor())
                .imgUrl(imgUrl)
                .build();

        return convertToResponse(categoryRepository.save(newCategory));
    }

    @Override
    public List<CategoryResponse> read() {
        List<Object[]> results = categoryRepository.findAllWithItemCount();
        return results.stream().map(result -> {
            CategoryEntity category = (CategoryEntity) result[0];
            Long count = (Long) result[1];
            CategoryResponse resp = convertToResponse(category);
            resp.setItems(count.intValue());
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    public void delete(String categoryId) {
        CategoryEntity existingCategory = categoryRepository.findByExternalIdAndDeletedAt(categoryId, 0L)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        fileUploadService.deleteFile(existingCategory.getImgUrl());
        categoryRepository.delete(existingCategory);
    }

    private CategoryResponse convertToResponse(CategoryEntity category) {
        Integer itemsCount = itemRepository.countByCategoryIdAndDeletedAt(category.getId(), 0L);
        DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        ZoneId zone = ZoneId.of("Asia/Jakarta");

        String createdAtStr = category.getCreatedAt() != null ?
                Instant.ofEpochMilli(category.getCreatedAt()).atZone(zone).toLocalDateTime().format(dtf) : null;
        String updatedAtStr = category.getUpdatedAt() != null ?
                Instant.ofEpochMilli(category.getUpdatedAt()).atZone(zone).toLocalDateTime().format(dtf) : null;

        return CategoryResponse.builder()
                .categoryId(category.getExternalId()) // Frontend tetep dapet categoryId
                .name(category.getName())
                .description(category.getDescription())
                .bgColor(category.getBgColor())
                .imgUrl(category.getImgUrl())
                .createdAt(createdAtStr)
                .updatedAt(updatedAtStr)
                .items(itemsCount)
                .build();
    }
}