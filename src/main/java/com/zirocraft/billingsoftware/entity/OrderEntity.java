package com.zirocraft.billingsoftware.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.zirocraft.billingsoftware.entity.enums.*;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "tbl_orders")
@Data @SuperBuilder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SQLDelete(sql = "UPDATE tbl_orders SET deleted_at = ROUND(UNIX_TIMESTAMP(NOW(3)) * 1000) WHERE id = ?")
public class OrderEntity extends BaseTenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id", nullable = false)
    @JsonIgnoreProperties(value = {"storeId", "externalId", "deletedAt", "createdAt", "updatedAt",
            "openingBalance", "totalSales", "totalSalesCash", "totalSalesNonCash", "totalExpenses",
            "expectedBalance", "actualBalance", "variance", "user", "openedBy", "closedBy"})
    private ShiftEntity shift;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by") // Sinkron dengan DB: created_by
    @JsonIgnoreProperties(value = {"email", "phone", "status", "emailVerifiedAt", "passwordChangedAt",
            "lastLogin", "failedLoginCount", "lockedUntil", "deletedAt", "createdAt", "updatedAt"})
    private UserEntity createdBy;

    @Column(name = "order_number", nullable = false)
    private String orderNumber;

    @Column(name = "business_date", nullable = false)
    private LocalDate businessDate;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "table_number")
    private String tableNumber;

    @Column(name = "sub_total", precision = 19, scale = 4)
    private BigDecimal subTotal;

    @Column(name = "discount_amount", precision = 19, scale = 4)
    private BigDecimal discountAmount;

    @Column(name = "tax_amount", precision = 19, scale = 4)
    private BigDecimal taxAmount;

    @Column(name = "service_amount", precision = 19, scale = 4)
    private BigDecimal serviceAmount;

    @Column(name = "rounding_amount", precision = 19, scale = 4)
    private BigDecimal roundingAmount;

    @Column(name = "total_amount", precision = 19, scale = 4, nullable = false)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status")
    private OrderStatus orderStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus;

    @Column(name = "payment_method", length = 32)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_status")
    private FulfillmentStatus fulfillmentStatus;

    @Column(name = "idempotency_key", unique = true)
    private String idempotencyKey;

    @Column(name = "receipt_snapshot_json", columnDefinition = "JSON")
    private String receiptSnapshotJson;

    @Column(name = "void_reason")
    private String voidReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "void_by")
    @JsonIgnoreProperties(value = {"email", "phone", "status", "emailVerifiedAt", "passwordChangedAt",
            "lastLogin", "failedLoginCount", "lockedUntil", "deletedAt", "createdAt", "updatedAt"})
    private UserEntity voidBy;

    @Column(name = "void_at")
    private Long voidAt;

    @Version
    @Builder.Default
    private Long version = 0L;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items;
}