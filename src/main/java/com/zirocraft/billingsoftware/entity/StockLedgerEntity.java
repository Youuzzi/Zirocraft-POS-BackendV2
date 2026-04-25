package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Table(name = "tbl_stock_ledger")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true) // FIX: Sinkronisasi Lombok
public class StockLedgerEntity extends BaseTenantEntity { // FIX: Isolasi SaaS

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemId;
    private String itemName;
    private String transactionType;

    // Logic dari tahap sebelumnya sudah terpasang (Presisi BigDecimal)
    @Column(precision = 19, scale = 4)
    private BigDecimal quantityChange;

    @Column(precision = 19, scale = 4)
    private BigDecimal balanceBefore;

    @Column(precision = 19, scale = 4)
    private BigDecimal balanceAfter;

    private String referenceNo;
    private String createdBy;

    @CreationTimestamp
    private Timestamp createdAt;
}