package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Setiap pencarian item wajib menyertakan storeId.
 * Method tanpa storeId sengaja tidak ada di sini.
 */
public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

    Optional<ItemEntity> findByStoreIdAndExternalIdAndDeletedAt(Long storeId, String externalId, Long deletedAt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM ItemEntity i
        WHERE i.externalId = :externalId
          AND i.storeId = :storeId
          AND i.deletedAt = 0
        """)
    Optional<ItemEntity> findByStoreIdAndExternalIdForUpdate(
            @Param("storeId") Long storeId,
            @Param("externalId") String externalId
    );

    long countByStoreIdAndCategoryIdAndDeletedAt(Long storeId, Long categoryId, Long deletedAt);

    long countByStoreIdAndDeletedAt(Long storeId, Long deletedAt);

    Page<ItemEntity> findByStoreIdAndDeletedAt(Long storeId, Long deletedAt, Pageable pageable);
}