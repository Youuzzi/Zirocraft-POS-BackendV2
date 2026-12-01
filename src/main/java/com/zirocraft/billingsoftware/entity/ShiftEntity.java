package com.zirocraft.billingsoftware.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.SQLDelete;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "tbl_shifts")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Filter(name = "tenantFilter", condition = "store_id = :tenantId")
@Filter(name = "deletedFilter", condition = "deleted_at = 0")
@SQLDelete(sql = "UPDATE tbl_shifts SET deleted_at = ROUND(UNIX_TIMESTAMP(NOW(3)) * 1000) WHERE id = ?")
public class ShiftEntity extends BaseTenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties(value = {"email", "phone", "status", "emailVerifiedAt", "passwordChangedAt",
            "lastLogin", "failedLoginCount", "lockedUntil", "deletedAt", "createdAt", "updatedAt"})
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
    @JsonIgnoreProperties(value = {"email", "phone", "status", "emailVerifiedAt", "passwordChangedAt",
            "lastLogin", "failedLoginCount", "lockedUntil", "deletedAt", "createdAt", "updatedAt"})
    private UserEntity openedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "closed_by")
    @JsonIgnoreProperties(value = {"email", "phone", "status", "emailVerifiedAt", "passwordChangedAt",
            "lastLogin", "failedLoginCount", "lockedUntil", "deletedAt", "createdAt", "updatedAt"})
    private UserEntity closedBy;
}