package com.zirocraft.billingsoftware.entity;

import com.zirocraft.billingsoftware.entity.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Filter;

import java.math.BigDecimal;

@Entity
@Table(name = "tbl_stock_ledger")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Filter(name = "tenantFilter", condition = "store_id = :tenantId")
public class StockLedgerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false, updatable = false)
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemEntity item;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Column(
            name = "quantity_change",
            precision = 19,
            scale = 4,
            nullable = false
    )
    private BigDecimal quantityChange;

    @Column(
            name = "balance_before",
            precision = 19,
            scale = 4,
            nullable = false
    )
    private BigDecimal balanceBefore;

    @Column(
            name = "balance_after",
            precision = 19,
            scale = 4,
            nullable = false
    )
    private BigDecimal balanceAfter;

    @Column(name = "reference_no")
    private String referenceNo;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserEntity createdBy;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @PrePersist
    public void onPrePersist() {
        if (this.storeId == null) {
            throw new IllegalStateException(
                    "[PHASE-1] StockLedgerEntity storeId must be set explicitly before persist. "
                            + "Tenant context fallback is not allowed."
            );
        }

        if (this.createdAt == null) {
            this.createdAt = System.currentTimeMillis();
        }
    }
}

