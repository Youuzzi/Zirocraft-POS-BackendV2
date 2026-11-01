package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.MembershipEntity;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.StoreRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Membership toko. Semua query di sini sudah dibatasi store_id oleh tenantFilter
 * ketika filter aktif, dan tetap eksplisit di parameter.
 */
@Repository
public interface MembershipRepository extends JpaRepository<MembershipEntity, Long> {

    Optional<MembershipEntity> findByStoreIdAndUser_IdAndDeletedAt(Long storeId, Long userId, Long deletedAt);

    Optional<MembershipEntity> findByStoreIdAndUser_ExternalIdAndDeletedAt(
            Long storeId,
            String userExternalId,
            Long deletedAt
    );

    List<MembershipEntity> findByUser_IdAndDeletedAt(Long userId, Long deletedAt);

    List<MembershipEntity> findByStoreIdAndRoleInAndStatusAndDeletedAt(
            Long storeId,
            Collection<StoreRole> roles,
            MembershipStatus status,
            Long deletedAt
    );

    Page<MembershipEntity> findByStoreIdAndDeletedAt(Long storeId, Long deletedAt, Pageable pageable);
}