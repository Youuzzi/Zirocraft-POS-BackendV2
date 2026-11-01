package com.zirocraft.billingsoftware.entity;

import com.zirocraft.billingsoftware.entity.enums.PlatformRole;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "tbl_platform_memberships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformMembershipEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform_role", nullable = false, length = 32, updatable = false)
    private PlatformRole platformRole;

    @Column(name = "granted_by_user_id", updatable = false)
    private Long grantedByUserId;

    @Column(name = "granted_at", nullable = false, updatable = false)
    private Long grantedAt;

    @Column(name = "revoked_by_user_id")
    private Long revokedByUserId;

    @Column(name = "revoked_at")
    private Long revokedAt;

    public boolean isActive() {
        return revokedAt == null;
    }

    @PrePersist
    void onPrePersist() {
        if (externalId == null || externalId.isBlank()) {
            externalId = UUID.randomUUID().toString();
        }
        if (grantedAt == null) {
            grantedAt = System.currentTimeMillis();
        }
    }
}