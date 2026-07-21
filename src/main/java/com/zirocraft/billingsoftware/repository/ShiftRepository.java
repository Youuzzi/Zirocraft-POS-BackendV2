package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import jakarta.persistence.*;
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
}