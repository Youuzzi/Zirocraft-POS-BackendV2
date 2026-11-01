package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.AuthSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSessionEntity, Long> {

    Optional<AuthSessionEntity> findByExternalId(String externalId);

    List<AuthSessionEntity> findByUser_IdAndRevokedAtIsNull(Long userId);
}