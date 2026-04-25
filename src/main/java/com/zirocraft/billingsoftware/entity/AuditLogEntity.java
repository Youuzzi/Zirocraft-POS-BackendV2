package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.sql.Timestamp;

@Entity
@Table(name = "tbl_audit_logs")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true) // FIX: Sinkronisasi Lombok
public class AuditLogEntity extends BaseTenantEntity { // FIX: Isolasi SaaS

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String actorEmail;
    private String actionType;
    private String targetName;

    @Column(columnDefinition = "TEXT")
    private String details;

    private String terminalId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private Timestamp createdAt;
}