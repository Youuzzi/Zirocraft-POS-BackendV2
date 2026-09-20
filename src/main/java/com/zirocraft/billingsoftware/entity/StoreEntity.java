package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * StoreEntity: System-Scoped Entity untuk tabel tbl_stores.
 * - Sengaja TANPA anotasi @Filter agar background job bisa membaca seluruh daftar toko tanpa dibatasi tenant.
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
    private String tenantId;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "phone")
    private String phone;

    @Column(name = "created_at")
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    @Column(name = "deleted_at")
    private Long deletedAt = 0L;

    @PrePersist
    public void onPrePersist() {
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