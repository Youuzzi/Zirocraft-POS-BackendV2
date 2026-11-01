package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.util.UUID;

/** Audit log platform. Tidak terikat toko. Hanya boleh INSERT. */
@Entity
@Table(name = "tbl_platform_audit_logs")
@Immutable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformAuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @Column(name = "actor_user_id", updatable = false)
    private Long actorUserId;

    @Column(name = "action_type", nullable = false, updatable = false, length = 64)
    private String actionType;

    @Column(name = "target_user_id", updatable = false)
    private Long targetUserId;

    @Column(name = "target_ref", updatable = false, length = 64)
    private String targetRef;

    @Column(name = "details", updatable = false, columnDefinition = "JSON")
    private String details;

    @Column(name = "ip_address", updatable = false, length = 64)
    private String ipAddress;

    @Column(name = "user_agent", updatable = false, length = 255)
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Long createdAt;

    @PrePersist
    void onPrePersist() {
        if (externalId == null || externalId.isBlank()) {
            externalId = UUID.randomUUID().toString();
        }
        if (createdAt == null) {
            createdAt = System.currentTimeMillis();
        }
    }
}