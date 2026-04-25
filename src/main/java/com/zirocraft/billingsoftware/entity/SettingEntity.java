package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tbl_settings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true) // FIX: Sinkronisasi Lombok
public class SettingEntity extends BaseTenantEntity { // FIX: Isolasi SaaS

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String storeName;
    private BigDecimal defaultFloatAmount;
    private String currencySymbol;
}