package com.zirocraft.billingsoftware.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

import java.util.UUID;

/**
 * Identitas pengguna global (tbl_users). Satu email = satu identitas.
 * Akses ke toko tertentu ada di MembershipEntity, bukan di sini.
 */
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "tbl_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE tbl_users SET deleted_at = ROUND(UNIX_TIMESTAMP(NOW(3)) * 1000) WHERE id = ?")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @Column(name = "email", nullable = false, unique = true, length = 320)
    private String email;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false, length = 255)
    private String password;

    @Column(name = "full_name", nullable = false, length = 255)
    private String name;

    @Column(name = "phone", length = 32)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @JsonIgnore
    @Column(name = "email_verified_at")
    private Long emailVerifiedAt;

    @JsonIgnore
    @Column(name = "password_changed_at")
    private Long passwordChangedAt;

    @JsonIgnore
    @Column(name = "last_login_at")
    private Long lastLogin;

    @JsonIgnore
    @Column(name = "failed_login_count", nullable = false)
    @Builder.Default
    private Integer failedLoginCount = 0;

    @JsonIgnore
    @Column(name = "locked_until")
    private Long lockedUntil;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    @JsonIgnore
    @Builder.Default
    @Column(name = "deleted_at", nullable = false)
    private Long deletedAt = 0L;

    @PrePersist
    void onPrePersist() {
        if (externalId == null || externalId.isBlank()) {
            externalId = UUID.randomUUID().toString();
        }
        normalizeEmail();
        if (createdAt == null) {
            createdAt = System.currentTimeMillis();
        }
        if (deletedAt == null) {
            deletedAt = 0L;
        }
        if (failedLoginCount == null) {
            failedLoginCount = 0;
        }
    }

    @PreUpdate
    void onPreUpdate() {
        normalizeEmail();
        updatedAt = System.currentTimeMillis();
    }

    private void normalizeEmail() {
        if (email != null) {
            email = email.trim().toLowerCase();
        }
    }
}