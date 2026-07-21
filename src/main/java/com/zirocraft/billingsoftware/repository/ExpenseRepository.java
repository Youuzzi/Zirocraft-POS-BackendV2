package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {
    // Ambil biaya aktif dalam satu shift
    List<ExpenseEntity> findByShiftIdAndDeletedAt(Long shiftId, Long deletedAt);

    // Ambil semua biaya aktif (untuk laporan owner)
    List<ExpenseEntity> findByDeletedAt(Long deletedAt);
}