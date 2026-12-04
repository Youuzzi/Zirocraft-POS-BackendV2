package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.CategoryEntity;
import com.zirocraft.billingsoftware.entity.ItemEntity;
import com.zirocraft.billingsoftware.io.CategoryRequest;
import com.zirocraft.billingsoftware.io.ItemRequest;
import com.zirocraft.billingsoftware.repository.CategoryRepository;
import com.zirocraft.billingsoftware.repository.ItemRepository;
import com.zirocraft.billingsoftware.repository.StockLedgerRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.service.FileUploadService;
import com.zirocraft.billingsoftware.util.SanitizerUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LegacyMediaServiceTransactionFailureTest {
    private static final Long STORE_ID = 41L;
    private FileUploadService uploads;
    private CategoryRepository categories;
    private ItemRepository items;
    private SanitizerUtil sanitizer;
    private AuditServiceImpl audit;
    private StockLedgerRepository stockLedger;
    private UserRepository users;

    @BeforeEach
    void setUp() {
        uploads = mock(FileUploadService.class);
        categories = mock(CategoryRepository.class);
        items = mock(ItemRepository.class);
        sanitizer = mock(SanitizerUtil.class);
        audit = mock(AuditServiceImpl.class);
        stockLedger = mock(StockLedgerRepository.class);
        users = mock(UserRepository.class);
        StoreContext.setScope(STORE_ID);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("operator@example.test", "n/a"));
        when(sanitizer.cleanTextOnly(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        StoreContext.clear();
        SecurityContextHolder.clearContext();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void itemCreateValidatesCategoryBeforeAttemptingUpload() {
        when(categories.findByStoreIdAndExternalIdAndDeletedAt(STORE_ID, "missing", 0L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService().add(itemRequest("missing"), nonEmptyUpload()))
                .isInstanceOf(RuntimeException.class);

        verify(uploads, never()).uploadFile(any());
    }

    @Test
    void itemCreateRemovesNewUploadWhenItemPersistenceFails() {
        when(categories.findByStoreIdAndExternalIdAndDeletedAt(STORE_ID, "category-1", 0L))
                .thenReturn(Optional.of(category("category-1", "Drinks")));
        when(uploads.uploadFile(any())).thenReturn("/uploads/new-item.png");
        when(items.save(any(ItemEntity.class))).thenThrow(new IllegalStateException("database unavailable"));
        TransactionSynchronizationManager.initSynchronization();

        assertThatThrownBy(() -> itemService().add(itemRequest("category-1"), nonEmptyUpload()))
                .isInstanceOf(IllegalStateException.class);

        completeRollbackAndVerify("/uploads/new-item.png");
        verify(audit, never()).log(any(), any(), any(), any(), any());
    }

    @Test
    void categoryCreateRemovesNewUploadWhenCategoryPersistenceFails() {
        when(uploads.uploadFile(any())).thenReturn("/uploads/new-category.png");
        when(categories.save(any(CategoryEntity.class)))
                .thenThrow(new IllegalStateException("database unavailable"));
        TransactionSynchronizationManager.initSynchronization();
        CategoryServiceImpl service = new CategoryServiceImpl(categories, uploads, items, sanitizer);

        assertThatThrownBy(() -> service.add(categoryRequest(), nonEmptyUpload()))
                .isInstanceOf(IllegalStateException.class);

        completeRollbackAndVerify("/uploads/new-category.png");
    }

    @Test
    void itemReplacementKeepsOldImageWhenItemPersistenceFailsAndCleansNewImage() {
        CategoryEntity category = category("category-1", "Drinks");
        ItemEntity existing = ItemEntity.builder()
                .storeId(STORE_ID)
                .externalId("item-1")
                .name("Old item")
                .stock(BigDecimal.TEN)
                .category(category)
                .imgUrl("/uploads/old-item.png")
                .build();
        when(items.findByStoreIdAndExternalIdAndDeletedAt(STORE_ID, "item-1", 0L))
                .thenReturn(Optional.of(existing));
        when(users.findByStoreIdAndEmailAndDeletedAt(STORE_ID, "operator@example.test", 0L))
                .thenReturn(Optional.empty());
        when(uploads.uploadFile(any())).thenReturn("/uploads/replacement.png");
        when(items.save(any(ItemEntity.class))).thenThrow(new IllegalStateException("database unavailable"));
        TransactionSynchronizationManager.initSynchronization();

        assertThatThrownBy(() -> itemService().update("item-1", itemRequest("category-1"), nonEmptyUpload()))
                .isInstanceOf(IllegalStateException.class);

        completeRollbackAndVerify("/uploads/replacement.png");
        verify(uploads, never()).deleteFile("/uploads/old-item.png");
    }

    @Test
    void categoryDeleteRemovesImageOnlyAfterDatabaseCommit() {
        CategoryEntity existing = category("category-1", "Drinks");
        existing.setImgUrl("/uploads/category.png");
        when(categories.findByStoreIdAndExternalIdAndDeletedAt(STORE_ID, "category-1", 0L))
                .thenReturn(Optional.of(existing));
        TransactionSynchronizationManager.initSynchronization();
        CategoryServiceImpl service = new CategoryServiceImpl(categories, uploads, items, sanitizer);

        service.delete("category-1");

        verify(uploads, never()).deleteFile("/uploads/category.png");
        synchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(uploads).deleteFile("/uploads/category.png");
        verify(categories).delete(existing);
    }

    @Test
    void itemReplacementDeletesPreviousImageOnlyAfterCommit() {
        CategoryEntity category = category("category-1", "Drinks");
        ItemEntity existing = ItemEntity.builder()
                .storeId(STORE_ID)
                .externalId("item-1")
                .name("Old item")
                .price(BigDecimal.valueOf(500))
                .stock(BigDecimal.TEN)
                .category(category)
                .imgUrl("/uploads/old-item.png")
                .createdAt(1L)
                .build();
        when(items.findByStoreIdAndExternalIdAndDeletedAt(STORE_ID, "item-1", 0L))
                .thenReturn(Optional.of(existing));
        when(users.findByStoreIdAndEmailAndDeletedAt(STORE_ID, "operator@example.test", 0L))
                .thenReturn(Optional.empty());
        when(uploads.uploadFile(any())).thenReturn("/uploads/replacement.png");
        when(items.save(any(ItemEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TransactionSynchronizationManager.initSynchronization();

        itemService().update("item-1", itemRequest("category-1"), nonEmptyUpload());

        verify(uploads, never()).deleteFile(any());
        synchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(uploads).deleteFile("/uploads/old-item.png");
        verify(uploads, never()).deleteFile("/uploads/replacement.png");
    }

    @Test
    void categoryDeleteKeepsImageWhenDatabaseTransactionRollsBack() {
        CategoryEntity existing = category("category-1", "Drinks");
        existing.setImgUrl("/uploads/category.png");
        when(categories.findByStoreIdAndExternalIdAndDeletedAt(STORE_ID, "category-1", 0L))
                .thenReturn(Optional.of(existing));
        TransactionSynchronizationManager.initSynchronization();
        CategoryServiceImpl service = new CategoryServiceImpl(categories, uploads, items, sanitizer);

        service.delete("category-1");

        synchronizations().forEach(
                sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        verify(uploads, never()).deleteFile("/uploads/category.png");
    }

    private ItemServiceImpl itemService() {
        return new ItemServiceImpl(uploads, categories, items, sanitizer, audit, stockLedger, users);
    }

    private ItemRequest itemRequest(String categoryId) {
        return ItemRequest.builder()
                .name("New item")
                .sku("NEW-001")
                .price(BigDecimal.valueOf(1000))
                .categoryId(categoryId)
                .description("description")
                .stock(10)
                .build();
    }

    private CategoryRequest categoryRequest() {
        return CategoryRequest.builder().name("Drinks").description("Description").bgColor("#fff").build();
    }

    private CategoryEntity category(String externalId, String name) {
        return CategoryEntity.builder().storeId(STORE_ID).externalId(externalId).name(name).build();
    }

    private MockMultipartFile nonEmptyUpload() {
        return new MockMultipartFile("file", "image.png", "image/png", new byte[]{1, 2, 3});
    }

    private void completeRollbackAndVerify(String expectedUrl) {
        synchronizations().forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        verify(uploads).deleteFile(expectedUrl);
    }

    private List<TransactionSynchronization> synchronizations() {
        return new ArrayList<>(TransactionSynchronizationManager.getSynchronizations());
    }
}
