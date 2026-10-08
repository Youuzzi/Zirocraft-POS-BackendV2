package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.AuditLogEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.repository.AuditLogRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void log(
            String actorEmail,
            String action,
            String target,
            String details,
            String terminalId
    ) {
        // Audit harus selalu masuk ke scope toko yang eksplisit.
        Long storeId = StoreContext.getStoreId();

        UserEntity user = null;

        // SYSTEM tidak merepresentasikan akun pengguna.
        if (actorEmail != null && !actorEmail.equals("SYSTEM")) {
            user = userRepository
                    .findByStoreIdAndEmailAndDeletedAt(
                            storeId,
                            actorEmail,
                            0L
                    )
                    .orElse(null);
        }

        AuditLogEntity entry = AuditLogEntity.builder()
                .storeId(storeId)
                .user(user)
                .actionType(action)
                .targetName(target)
                .details(details)
                .terminalId(
                        terminalId != null ? terminalId : "SYSTEM"
                )
                .build();

        auditLogRepository.save(entry);
    }
}