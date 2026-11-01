package com.zirocraft.billingsoftware.entity;

import com.zirocraft.billingsoftware.entity.enums.SessionRevokeReason;
import com.zirocraft.billingsoftware.entity.enums.SessionScope;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "tbl_auth_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserEntity user;

    /** Salinan baca-saja dari kolom user_id, aman dipakai tanpa memuat relasi. */
    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope", nullable = false, updatable = false)
    private SessionScope scope;

    @Column(name = "store_id", updatable = false)
    private Long storeId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Long createdAt;

    @Column(name = "last_seen_at", nullable = false)
    private Long lastSeenAt;

    @Column(name = "idle_expires_at", nullable = false)
    private Long idleExpiresAt;

    @Column(name = "absolute_expires_at", nullable = false, updatable = false)
    private Long absoluteExpiresAt;

    @Column(name = "revoked_at")
    private Long revokedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "revoked_reason")
    private SessionRevokeReason revokedReason;

    @Column(name = "device_info", length = 255)
    private String deviceInfo;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    public boolean isRevoked() {
        return revokedAt != null;
    }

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