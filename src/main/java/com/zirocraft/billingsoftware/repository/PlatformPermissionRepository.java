package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.PlatformPermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlatformPermissionRepository extends JpaRepository<PlatformPermissionEntity, String> {
}