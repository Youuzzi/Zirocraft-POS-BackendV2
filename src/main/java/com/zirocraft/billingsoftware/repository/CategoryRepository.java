package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    @Query("""
        SELECT c, COUNT(i) FROM CategoryEntity c 
        LEFT JOIN ItemEntity i ON i.category = c AND i.deletedAt = 0 
        WHERE c.deletedAt = 0 GROUP BY c
    """)
    List<Object[]> findAllWithItemCount();

    // SINKRONISASI: Ganti findByCategoryId ke findByExternalId
    Optional<CategoryEntity> findByExternalIdAndDeletedAt(String externalId, Long deletedAt);
}