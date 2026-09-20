package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.StoreEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * StoreRepository: System-Scoped Store Access.
 * - Tidak terpengaruh Hibernate tenant filter.
 * - Digunakan oleh background job (akses semua toko) maupun fitur admin (spesifik tenant/ID).
 */
@Repository
public interface StoreRepository extends JpaRepository<StoreEntity, Long> {

    List<StoreEntity> findByDeletedAt(Long deletedAt);

    List<StoreEntity> findByTenantIdAndDeletedAt(String tenantId, Long deletedAt);

    Optional<StoreEntity> findByIdAndDeletedAt(Long id, Long deletedAt);
}