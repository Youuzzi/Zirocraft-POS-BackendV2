package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "tbl_auth_refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @Column(name = "session_id", nullable = false, updatable = false)
    private Long sessionId;

    /** SHA-256 hex dari refresh token. Kolom database CHAR(64). */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "token_hash", nullable = false, unique = true, updatable = false, length = 64)
    private String tokenHash;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Long issuedAt;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private Long expiresAt;

    @Column(name = "used_at")
    private Long usedAt;

    @Column(name = "replaced_by_id")
    private Long replacedById;

    @Column(name = "revoked_at")
    private Long revokedAt;

    @PrePersist
    void onPrePersist() {
        if (externalId == null || externalId.isBlank()) {
            externalId = UUID.randomUUID().toString();
        }
        if (issuedAt == null) {
            issuedAt = System.currentTimeMillis();
        }
    }
}