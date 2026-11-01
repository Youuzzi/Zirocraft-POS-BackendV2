package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.AuditLogEntity;
import com.zirocraft.billingsoftware.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/admin/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit", description = "System audit logs and tracking")
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @Operation(summary = "Get Audit Logs", description = "Mendapatkan log aktivitas toko aktif (Owner Only)")
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    public List<AuditLogEntity> getLogs() {
        Long storeId = StoreContext.getStoreId();
        try {
            return auditLogRepository.findByStoreId(storeId, Sort.by(Sort.Direction.DESC, "createdAt"));
        } catch (Exception e) {
            // Perilaku lama dipertahankan. Catatan: error sebaiknya dilaporkan, bukan disembunyikan.
            return new ArrayList<>();
        }
    }
}