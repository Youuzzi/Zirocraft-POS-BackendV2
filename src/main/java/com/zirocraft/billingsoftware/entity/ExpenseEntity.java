package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Table(name = "tbl_expenses")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ExpenseEntity extends BaseTenantEntity { // FIX: SaaS Isolation

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long shiftId;
    private String description;

    @Column(precision = 19, scale = 4) // FIX: Financial Integrity
    private BigDecimal amount;

    private String userId;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp createdAt;
}