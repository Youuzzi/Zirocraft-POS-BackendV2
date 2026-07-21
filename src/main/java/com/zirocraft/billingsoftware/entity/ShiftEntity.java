package com.zirocraft.billingsoftware.entity;

import com.zirocraft.billingsoftware.config.TenantConfig;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.SQLDelete;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tbl_shifts")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Filter(name = "tenantFilter", condition = "store_id = :tenantId")
@Filter(name = "deletedFilter", condition = "deleted_at = 0")
@SQLDelete(sql = "UPDATE tbl_shifts SET deleted_at = ROUND(UNIX_TIMESTAMP(NOW(3)) * 1000) WHERE id = ?")
public class ShiftEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false, updatable = false)
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "business_date", nullable = false)
    private LocalDate businessDate;

    @Column(name = "start_time")
    private Long startTime;

    @Column(name = "end_time")
    private Long endTime;

    @Column(name = "opening_balance", precision = 19, scale = 4)
    private BigDecimal openingBalance;

    @Column(name = "total_sales", precision = 19, scale = 4)
    private BigDecimal totalSales;

    @Column(name = "total_sales_cash", precision = 19, scale = 4)
    private BigDecimal totalSalesCash;

    @Column(name = "total_sales_non_cash", precision = 19, scale = 4)
    private BigDecimal totalSalesNonCash;

    @Column(name = "total_expenses", precision = 19, scale = 4)
    private BigDecimal totalExpenses;

    @Column(name = "expected_balance", precision = 19, scale = 4)
    private BigDecimal expectedBalance;

    @Column(name = "actual_balance", precision = 19, scale = 4)
    private BigDecimal actualBalance;

    @Column(precision = 19, scale = 4)
    private BigDecimal variance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShiftStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opened_by", nullable = false)
    private UserEntity openedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "closed_by")
    private UserEntity closedBy;

    @Builder.Default @Column(name = "deleted_at", nullable = false)
    private Long deletedAt = 0L;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    @PrePersist
    public void onPrePersist() {
        if (this.storeId == null) this.storeId = TenantConfig.getStoreId();
        if (this.createdAt == null) this.createdAt = System.currentTimeMillis();
        if (this.deletedAt == null) this.deletedAt = 0L;
    }

    @PreUpdate
    public void onPreUpdate() {
        this.updatedAt = System.currentTimeMillis();
    }
}