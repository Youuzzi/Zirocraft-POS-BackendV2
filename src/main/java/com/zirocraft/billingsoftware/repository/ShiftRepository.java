package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<ShiftEntity, Long> {

    // Mencari shift yang sedang berjalan (OPEN) untuk user tertentu
    Optional<ShiftEntity> findByUserEmailAndStatusAndDeletedAt(String email, ShiftStatus status, Long deletedAt);

    // List riwayat tutup toko
    List<ShiftEntity> findByStatusAndDeletedAtOrderByEndTimeDesc(ShiftStatus status, Long deletedAt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShiftEntity s WHERE s.id = :id AND s.deletedAt = 0")
    Optional<ShiftEntity> findByIdForUpdate(@Param("id") Long id);

    // =========================================================================
    // PHASE 1: TENANT-ISOLATED METHODS
    // =========================================================================

    // Dipakai oleh ShiftCleanupTask (Patroli Shift Stale)
    List<ShiftEntity> findByStoreIdAndStatusAndDeletedAt(
            Long storeId,
            ShiftStatus status,
            Long deletedAt
    );

    // Pencarian riwayat shift yang dibatasi ke store tertentu
    List<ShiftEntity> findByStoreIdAndStatusAndDeletedAtOrderByEndTimeDesc(
            Long storeId,
            ShiftStatus status,
            Long deletedAt
    );

    // Dipakai oleh OrderServiceImpl agar validasi shift tidak terobos store lain
    Optional<ShiftEntity> findByIdAndStoreIdAndDeletedAt(
            Long id,
            Long storeId,
            Long deletedAt
    );
}