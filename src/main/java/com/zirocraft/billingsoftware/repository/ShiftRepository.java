package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Setiap pencarian shift wajib menyertakan storeId.
 * Method tanpa storeId sengaja tidak ada di sini.
 */
@Repository
public interface ShiftRepository extends JpaRepository<ShiftEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShiftEntity s WHERE s.id = :id AND s.storeId = :storeId AND s.deletedAt = 0")
    Optional<ShiftEntity> findByIdAndStoreIdForUpdate(@Param("id") Long id, @Param("storeId") Long storeId);

    Optional<ShiftEntity> findByIdAndStoreIdAndDeletedAt(Long id, Long storeId, Long deletedAt);

    Optional<ShiftEntity> findByUser_EmailAndStoreIdAndStatusAndDeletedAt(
            String email,
            Long storeId,
            ShiftStatus status,
            Long deletedAt
    );

    // Dipakai ShiftCleanupTask
    List<ShiftEntity> findByStoreIdAndStatusAndDeletedAt(Long storeId, ShiftStatus status, Long deletedAt);

    List<ShiftEntity> findByStoreIdAndStatusAndDeletedAtOrderByEndTimeDesc(
            Long storeId,
            ShiftStatus status,
            Long deletedAt
    );
}