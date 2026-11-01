package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.PlatformMembershipEntity;
import com.zirocraft.billingsoftware.entity.enums.PlatformRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlatformMembershipRepository extends JpaRepository<PlatformMembershipEntity, Long> {

    List<PlatformMembershipEntity> findByUser_IdAndRevokedAtIsNull(Long userId);

    Optional<PlatformMembershipEntity> findByUser_IdAndPlatformRoleAndRevokedAtIsNull(Long userId, PlatformRole platformRole);
}