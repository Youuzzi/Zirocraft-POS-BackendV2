package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.MembershipEntity;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.StoreRole;
import com.zirocraft.billingsoftware.repository.MembershipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Verifikasi PIN supervisor untuk otorisasi aksi sensitif.
 * PIN disimpan sebagai hash per membership. Verifikasi dilakukan terhadap
 * membership aktif di toko aktif yang memiliki hak override.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl {

    private static final Set<StoreRole> OVERRIDE_ROLES =
            EnumSet.of(StoreRole.ROLE_OWNER, StoreRole.ROLE_ADMIN, StoreRole.ROLE_SUPERVISOR);

    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public boolean verifySupervisorPin(String pin) {
        Long storeId = StoreContext.getStoreId();

        log.info("[SECURITY] Supervisor Override Attempt in Store: {}", storeId);

        List<MembershipEntity> candidates = membershipRepository
                .findByStoreIdAndRoleInAndStatusAndDeletedAt(
                        storeId,
                        OVERRIDE_ROLES,
                        MembershipStatus.ACTIVE,
                        0L
                );

        long now = System.currentTimeMillis();

        for (MembershipEntity membership : candidates) {
            if (membership.getPinHash() == null) {
                continue;
            }
            if (membership.getPinLockedUntil() != null && membership.getPinLockedUntil() > now) {
                continue;
            }
            if (passwordEncoder.matches(pin, membership.getPinHash())) {
                log.info("[SECURITY] Supervisor Override SUCCESS.");
                return true;
            }
        }

        log.warn("[SECURITY] Supervisor Override FAILED - Invalid PIN or Insufficient Role.");
        return false;
    }
}