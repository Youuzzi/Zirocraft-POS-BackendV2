package com.zirocraft.billingsoftware.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.StoreRole;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Membership user pada satu toko (tbl_store_memberships).
 * Satu user hanya punya satu role per toko (UNIQUE store_id, user_id di database).
 */
@Entity
@Table(name = "tbl_store_memberships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class MembershipEntity extends BaseTenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    private StoreRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private MembershipStatus status = MembershipStatus.ACTIVE;

    @JsonIgnore
    @Column(name = "pin_hash", length = 255)
    private String pinHash;

    @Column(name = "pin_attempts", nullable = false)
    @Builder.Default
    private Integer pinAttempts = 0;

    @Column(name = "pin_locked_until")
    private Long pinLockedUntil;

    @Column(name = "granted_by_user_id")
    private Long grantedByUserId;
}