package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tbl_ingredients")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class IngredientEntity extends BaseTenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // Contoh: Biji Kopi, Susu, Beras

    @Column(precision = 19, scale = 4)
    private BigDecimal stockQuantity; // Contoh: 10.5000 kg

    private String unit; // GR, ML, PCS, KG

    @Column(precision = 19, scale = 4)
    private BigDecimal minStockLevel; // Alert jika stok di bawah ini
}