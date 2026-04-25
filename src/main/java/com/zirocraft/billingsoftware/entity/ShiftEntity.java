package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Table(name = "tbl_shifts")
@Data @Builder
@NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ShiftEntity extends BaseTenantEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp startTime;

    private Timestamp endTime;

    @Column(precision = 19, scale = 4)
    private BigDecimal openingBalance;

    @Column(precision = 19, scale = 4)
    private BigDecimal totalSales;

    @Column(precision = 19, scale = 4)
    private BigDecimal totalExpenses;

    @Column(precision = 19, scale = 4)
    private BigDecimal expectedBalance;

    @Column(precision = 19, scale = 4)
    private BigDecimal actualBalance;

    @Column(precision = 19, scale = 4)
    private BigDecimal variance;

    private String status; // "OPEN" atau "CLOSED"
}