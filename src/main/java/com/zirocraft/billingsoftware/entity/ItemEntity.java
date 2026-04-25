package com.zirocraft.billingsoftware.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "tbl_items")
@Data @AllArgsConstructor @NoArgsConstructor @Builder
@EqualsAndHashCode(callSuper = true) // FIX: Sinkronisasi Lombok dengan Parent Entity
public class ItemEntity extends BaseTenantEntity { // FIX: Isolasi SaaS (Anti-IDOR)

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String itemId;

    private String name;
    @Column(precision = 19, scale = 4)
    private BigDecimal price;
    private String description;

    @Builder.Default
    @Column(nullable = false)
    private Integer stock = 0;

    @Builder.Default
    @Version
    private Long version = 0L;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    private Timestamp updateAt;

    private String imgUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    private CategoryEntity category;

    @PrePersist
    public void onCreate() {
        if (this.itemId == null) this.itemId = UUID.randomUUID().toString();
        super.onPrePersist(); // FIX: Panggil otomatis fungsi set storeId dari Parent
    }
}