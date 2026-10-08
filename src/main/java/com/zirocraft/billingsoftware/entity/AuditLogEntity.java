package com.zirocraft.billingsoftware.entity;

import com.zirocraft.billingsoftware.entity.enums.AuditSeverity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Filter;

import java.util.UUID;

@Entity
@Table(name = "tbl_audit_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Filter(name = "tenantFilter", condition = "store_id = :tenantId")
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false, updatable = false)
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false)
    private String externalId;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity")
    @Builder.Default
    private AuditSeverity severity = AuditSeverity.LOW;

    @Column(name = "target_name")
    private String targetName;

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(name = "before_data", columnDefinition = "JSON")
    private String beforeData;

    @Column(name = "after_data", columnDefinition = "JSON")
    private String afterData;

    @Column(name = "terminal_id")
    private String terminalId;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "device_info", columnDefinition = "TEXT")
    private String deviceInfo;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @PrePersist
    public void onPrePersist() {
        if (this.storeId == null) {
            throw new IllegalStateException(
                    "[PHASE-1] AuditLogEntity storeId must be set explicitly before persist. "
                            + "Tenant context fallback is not allowed."
            );
        }

        if (this.externalId == null) {
            this.externalId = "ADT-"
                    + UUID.randomUUID()
                    .toString()
                    .toUpperCase();
        }

        if (this.createdAt == null) {
            this.createdAt = System.currentTimeMillis();
        }
    }
}

