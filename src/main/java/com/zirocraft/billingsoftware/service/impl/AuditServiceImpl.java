package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.AuditLogEntity;
import com.zirocraft.billingsoftware.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl {
    private final AuditLogRepository auditLogRepository;

    public void log(String actorEmail, String action, String target, String details, String terminalId) {
        AuditLogEntity entry = AuditLogEntity.builder()
                .actorEmail(actorEmail)
                .actionType(action)
                .targetName(target)
                .details(details)
                .terminalId(terminalId)
                .build();
        auditLogRepository.save(entry);
    }

    // TIDAK ADA METHOD DELETE DI SINI (Immutable Policy)
}