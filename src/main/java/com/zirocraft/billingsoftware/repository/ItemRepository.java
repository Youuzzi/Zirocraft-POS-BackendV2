package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ItemRepository extends JpaRepository<ItemEntity, Long> {
    Optional<ItemEntity> findByItemId(String id);
    Integer countByCategoryId(Long id);

    Optional<ItemEntity> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM ItemEntity i WHERE i.name = :name")
    Optional<ItemEntity> findByNameForUpdate(@Param("name") String name);

    // FIX TAHAP 2: Kunci database berdasarkan UUID yang unik se-dunia
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM ItemEntity i WHERE i.itemId = :itemId")
    Optional<ItemEntity> findByItemIdForUpdate(@Param("itemId") String itemId);
}