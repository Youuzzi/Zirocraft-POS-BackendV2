package com.zirocraft.billingsoftware.entity;

import com.zirocraft.billingsoftware.entity.enums.BusinessSegment;
import com.zirocraft.billingsoftware.entity.enums.SizeTier;
import com.zirocraft.billingsoftware.entity.enums.TenantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * TenantEntity: pemilik usaha (level di atas toko).
 * Sistem-scoped: tanpa filter tenant, karena dibaca oleh platform.
 */
@Entity
@Table(name = "tbl_tenants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_segment", nullable = false)
    private BusinessSegment businessSegment;

    @Enumerated(EnumType.STRING)
    @Column(name = "size_tier", nullable = false)
    private SizeTier sizeTier;

    @Builder.Default
    @Column(name = "plan_code", nullable = false, length = 32)
    private String planCode = "BASIC";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TenantStatus status = TenantStatus.ACTIVE;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    @Builder.Default
    @Column(name = "deleted_at", nullable = false)
    private Long deletedAt = 0L;

    @PrePersist
    public void onPrePersist() {
        if (this.externalId == null || this.externalId.isBlank()) {
            this.externalId = UUID.randomUUID().toString();
        }
        if (this.createdAt == null) {
            this.createdAt = System.currentTimeMillis();
        }
        if (this.deletedAt == null) {
            this.deletedAt = 0L;
        }
    }

    @PreUpdate
    public void onPreUpdate() {
        this.updatedAt = System.currentTimeMillis();
    }
}