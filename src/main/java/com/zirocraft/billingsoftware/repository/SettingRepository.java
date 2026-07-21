package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.SettingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SettingRepository extends JpaRepository<SettingEntity, Long> {
    // SINKRONISASI V9.0: Cari settingan berdasarkan ID Toko yang lagi login
    Optional<SettingEntity> findByStoreId(Long storeId);
}