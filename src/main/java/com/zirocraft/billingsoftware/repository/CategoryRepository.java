package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    // FETCH SEMUA DATA + COUNT DALAM 1 TRIP (High Performance)
    // Menggunakan Object[] untuk menampung Entity dan Count sekaligus
    @Query("SELECT c, (SELECT count(i) FROM ItemEntity i WHERE i.category = c) " +
            "FROM CategoryEntity c")
    List<Object[]> findAllWithItemCount();

    Optional<CategoryEntity> findByCategoryId(String categoryId);
}