package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tbl_platform_permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformPermissionEntity {

    @Id
    @Column(name = "code", length = 64)
    private String code;

    @Column(name = "description", nullable = false, length = 255)
    private String description;
}