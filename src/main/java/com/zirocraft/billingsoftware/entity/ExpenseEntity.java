package com.zirocraft.billingsoftware.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.SQLDelete;

import java.math.BigDecimal;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "tbl_expenses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Filter(name = "tenantFilter", condition = "store_id = :tenantId")
@Filter(name = "deletedFilter", condition = "deleted_at = 0")
@SQLDelete(sql = "UPDATE tbl_expenses SET deleted_at = ROUND(UNIX_TIMESTAMP(NOW(3)) * 1000) WHERE id = ?")
public class ExpenseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false, updatable = false)
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id", nullable = false)
    private ShiftEntity shift;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    private String description;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    @Builder.Default
    @Column(name = "deleted_at", nullable = false)
    private Long deletedAt = 0L;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    @PrePersist
    public void onPrePersist() {
        if (this.storeId == null) {
            throw new IllegalStateException(
                    "[PHASE-1] ExpenseEntity storeId must be set explicitly before persist. "
                            + "Tenant context fallback is not allowed."
            );
        }

        if (this.deletedAt == null) {
            this.deletedAt = 0L;
        }

        if (this.createdAt == null) {
            this.createdAt = System.currentTimeMillis();
        }
    }

    @PreUpdate
    public void onPreUpdate() {
        this.updatedAt = System.currentTimeMillis();
    }
}