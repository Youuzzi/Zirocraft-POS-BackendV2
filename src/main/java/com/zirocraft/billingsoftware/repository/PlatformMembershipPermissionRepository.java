package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.PlatformMembershipPermissionEntity;
import com.zirocraft.billingsoftware.entity.PlatformMembershipPermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlatformMembershipPermissionRepository
        extends JpaRepository<PlatformMembershipPermissionEntity, PlatformMembershipPermissionId> {

    List<PlatformMembershipPermissionEntity> findById_PlatformMembershipId(Long platformMembershipId);
}