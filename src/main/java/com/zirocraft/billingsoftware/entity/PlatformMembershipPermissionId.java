package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PlatformMembershipPermissionId implements Serializable {

    @Column(name = "platform_membership_id", nullable = false)
    private Long platformMembershipId;

    @Column(name = "permission_code", nullable = false, length = 64)
    private String permissionCode;
}