package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tbl_platform_membership_permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformMembershipPermissionEntity {

    @EmbeddedId
    private PlatformMembershipPermissionId id;

    @Column(name = "granted_by_user_id")
    private Long grantedByUserId;

    @Column(name = "granted_at", nullable = false, updatable = false)
    private Long grantedAt;

    @PrePersist
    void onPrePersist() {
        if (grantedAt == null) {
            grantedAt = System.currentTimeMillis();
        }
    }
}