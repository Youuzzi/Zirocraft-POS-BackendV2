package com.zirocraft.billingsoftware.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tbl_order_items")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemId; // FIX TAHAP 2: Wajib simpan ID barang
    private String itemName;

    @Column(precision = 19, scale = 4)
    private BigDecimal price;

    private Integer quantity;

    @Column(precision = 19, scale = 4)
    private BigDecimal subTotal;

    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonIgnore // Penting: Biar gak infinite loop pas jadi JSON
    private OrderEntity order;
}