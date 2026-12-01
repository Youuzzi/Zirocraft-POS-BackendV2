package com.zirocraft.billingsoftware.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.zirocraft.billingsoftware.entity.enums.KitchenStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "tbl_order_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Derived from the parent order on persist. Always matches the order store.
     */
    @Column(name = "store_id", nullable = false, updatable = false)
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore
    private OrderEntity order;

    /**
     * Do not serialize the live catalog entity through historical order responses.
     * The order-line snapshots below are the stable, customer-facing record; the
     * catalog entity contains operational fields such as cost and stock.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @JsonIgnore
    private ItemEntity item;

    @Column(name = "item_name_snapshot", nullable = false)
    private String itemNameSnapshot;

    @Column(name = "base_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal basePrice;

    @Column(name = "final_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal finalPrice;

    /** Internal margin/cost data; never part of the order-line API representation. */
    @JsonIgnore
    @Column(name = "cost_snapshot", precision = 19, scale = 4, nullable = false)
    private BigDecimal costSnapshot;

    @Column(name = "tax_snapshot", precision = 19, scale = 4)
    private BigDecimal taxSnapshot;

    @Column(name = "discount_snapshot", precision = 19, scale = 4)
    private BigDecimal discountSnapshot;

    @Column(name = "service_snapshot", precision = 19, scale = 4)
    private BigDecimal serviceSnapshot;

    @Column(name = "modifier_snapshot", columnDefinition = "JSON")
    private String modifierSnapshot;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(name = "sub_total", precision = 19, scale = 4, nullable = false)
    private BigDecimal subTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "kitchen_status")
    private KitchenStatus kitchenStatus;

    @Column(name = "station_name")
    private String stationName;

    @Column(name = "is_void")
    @Builder.Default
    private Boolean isVoid = false;

    @Column(name = "void_reason", columnDefinition = "TEXT")
    private String voidReason;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", updatable = false)
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.storeId == null) {
            if (this.order == null || this.order.getStoreId() == null) {
                throw new IllegalStateException(
                        "[PHASE-1] OrderItemEntity storeId harus diturunkan dari order sebelum persist."
                );
            }
            this.storeId = this.order.getStoreId();
        }
        this.createdAt = System.currentTimeMillis();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = System.currentTimeMillis();
    }
}
