package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ShiftEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<ShiftEntity, Long> {
    // Digunakan untuk validasi apakah kasir masih punya sesi yang menggantung
    Optional<ShiftEntity> findByUserIdAndStatus(String userId, String status);

    // Untuk laporan histori Admin/Owner
    List<ShiftEntity> findByStatusOrderByEndTimeDesc(String status);
}