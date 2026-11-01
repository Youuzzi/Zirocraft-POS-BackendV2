package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.PlatformAuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Hanya INSERT dan query baca. Jangan tambahkan method hapus atau update. */
@Repository
public interface PlatformAuditLogRepository extends JpaRepository<PlatformAuditLogEntity, Long> {

    List<PlatformAuditLogEntity> findTop100ByActorUserIdOrderByCreatedAtDesc(Long actorUserId);
}