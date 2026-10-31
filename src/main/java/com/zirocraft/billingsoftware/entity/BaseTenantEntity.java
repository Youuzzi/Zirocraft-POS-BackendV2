package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.util.UUID;

/**
 * Base class untuk entity tenant-scoped.
 *
 * externalId:
 * - Identifier opaque untuk API dan referensi antar-layer.
 * - Dibuat otomatis (UUID v4, panjang 36) saat persist jika belum terisi.
 * - Unik per tabel (constraint UNIQUE di DB) dan tidak dapat diubah setelah insert.
 * - Entity yang tidak memerlukan identifier eksternal tidak perlu extend class ini.
 */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@FilterDef(
        name = "tenantFilter",
        parameters = @ParamDef(name = "tenantId", type = Long.class)
)
@Filter(name = "tenantFilter", condition = "store_id = :tenantId")
@FilterDef(name = "deletedFilter")
@Filter(name = "deletedFilter", condition = "deleted_at = 0")
public abstract class BaseTenantEntity {

    @Column(name = "store_id", nullable = false, updatable = false)
    private Long storeId;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @Builder.Default
    @Column(name = "deleted_at")
    private Long deletedAt = 0L;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    @PrePersist
    public void onPrePersist() {
        if (this.storeId == null) {
            throw new IllegalStateException(
                    "[PHASE-1] " + this.getClass().getSimpleName()
                            + " entity storeId must be set explicitly before persist. "
                            + "Tenant context fallback is not allowed."
            );
        }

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