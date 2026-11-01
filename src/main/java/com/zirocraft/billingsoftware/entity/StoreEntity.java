package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * StoreEntity: system-scoped untuk tabel tbl_stores.
 * - Tanpa @Filter tenant: background job dan admin platform membaca toko lintas tenant.
 * - tenantId mengacu ke tbl_tenants.id (FK di database). Disimpan sebagai kolom skalar.
 */
@Entity
@Table(name = "tbl_stores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class StoreEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "phone", length = 32)
    private String phone;

    @Column(name = "created_at")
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