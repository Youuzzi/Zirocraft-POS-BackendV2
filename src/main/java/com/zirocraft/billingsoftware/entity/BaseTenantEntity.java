package com.zirocraft.billingsoftware.entity;

import com.zirocraft.billingsoftware.config.TenantConfig;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@MappedSuperclass
@Getter @Setter
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = String.class))
@Filter(name = "tenantFilter", condition = "store_id = :tenantId")
public abstract class BaseTenantEntity {

    @Column(name = "store_id", nullable = false, updatable = false)
    private String storeId;

    // --- LOGIC AUTOMATION: ANTI-NULL GUARD ---
    @PrePersist
    public void onPrePersist() {
        // Otomatis ambil ID dari TenantConfig (yang diset oleh TenantFilter)
        if (this.storeId == null) {
            this.storeId = TenantConfig.getStoreId();
        }
    }
}