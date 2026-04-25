package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.AuditLogEntity;
import com.zirocraft.billingsoftware.repository.AuditLogRepository;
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
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_OWNER')") // CCTV ini hanya Owner yang boleh liat kelakuan Admin
    public List<AuditLogEntity> getLogs() {
        try {
            return auditLogRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}