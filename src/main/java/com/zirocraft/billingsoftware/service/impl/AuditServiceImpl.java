package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.AuditLogEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.repository.AuditLogRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl {
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public void log(String actorEmail, String action, String target, String details, String terminalId) {
        UserEntity user = null;

        // SINKRONISASI: Mencari user aktif (0L)
        if (actorEmail != null && !actorEmail.equals("SYSTEM")) {
            user = userRepository.findByEmailAndDeletedAt(actorEmail, 0L).orElse(null);
        }

        // LOGIKA MATANG BAPAK: Simpan ke tbl_audit_logs (Kotak Hitam)
        AuditLogEntity entry = AuditLogEntity.builder()
                .user(user)
                .actionType(action)
                .targetName(target)
                .details(details)
                .terminalId(terminalId != null ? terminalId : "SYSTEM")
                .build();

        auditLogRepository.save(entry);
    }
}