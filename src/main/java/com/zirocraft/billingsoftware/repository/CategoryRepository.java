package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Setiap pencarian kategori wajib menyertakan storeId.
 */
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    @Query("""
        SELECT c, COUNT(i)
        FROM CategoryEntity c
        LEFT JOIN ItemEntity i
               ON i.category = c
              AND i.deletedAt = 0
              AND i.storeId = c.storeId
        WHERE c.deletedAt = 0
          AND c.storeId = :storeId
        GROUP BY c
        """)
    List<Object[]> findAllWithItemCountByStoreId(@Param("storeId") Long storeId);

    Optional<CategoryEntity> findByStoreIdAndExternalIdAndDeletedAt(Long storeId, String externalId, Long deletedAt);
}