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

public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

    Optional<ItemEntity> findByExternalIdAndDeletedAt(String externalId, Long deletedAt);

    Page<ItemEntity> findByDeletedAt(Long deletedAt, Pageable pageable);

    Integer countByCategoryIdAndDeletedAt(Long categoryId, Long deletedAt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM ItemEntity i WHERE i.externalId = :externalId AND i.deletedAt = 0")
    Optional<ItemEntity> findByExternalIdForUpdate(@Param("externalId") String externalId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM ItemEntity i WHERE i.name = :name AND i.deletedAt = 0")
    Optional<ItemEntity> findByNameForUpdate(@Param("name") String name);

    // =========================================================================
    // PHASE 1: TENANT-ISOLATED METHODS
    // =========================================================================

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

    long countByStoreIdAndDeletedAt(Long storeId, Long deletedAt);

    // Method baru untuk mengambil item dengan paginasi yang terisolasi per toko/store
    Page<ItemEntity> findByStoreIdAndDeletedAt(Long storeId, Long deletedAt, Pageable pageable);
}