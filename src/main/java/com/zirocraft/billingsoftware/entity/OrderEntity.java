package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "tbl_orders")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true) // FIX: Sinkronisasi Lombok
public class OrderEntity extends BaseTenantEntity { // FIX: Isolasi SaaS

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, updatable = false)
    private String externalId;

    private String customerName;

    @Column(unique = true, nullable = false)
    private String orderNumber;

    private String tableNumber;

    @Column(precision = 19, scale = 4)
    private BigDecimal subTotal;

    @Column(precision = 19, scale = 4)
    private BigDecimal serviceCharge;

    @Column(precision = 19, scale = 4)
    private BigDecimal taxAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal rounding;

    @Column(precision = 19, scale = 4)
    private BigDecimal totalAmount;

    private String paymentType; // CASH, QRIS, PENDING
    private String userId;      // Email operator
    private Long shiftId;

    @Column(nullable = false)
    private String status;      // PENDING, COMPLETED, VOID

    private Integer queueNumber;

    @Column(unique = true)
    private String idempotencyKey;

    private String terminalId;
    private String created_by;
    private String finalized_by;

    private String voidReason;
    private String voidBy;
    private Timestamp voidAt;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp createdAt;

    // FIX: Tambah orphanRemoval=true agar saat item dibuang dari keranjang, langsung kehapus permanen dari DB
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items;
}