package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.AuditLogEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

    List<AuditLogEntity> findByStoreId(Long storeId, Sort sort);
}