package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.TenantConfig;
import com.zirocraft.billingsoftware.entity.SettingEntity;
import com.zirocraft.billingsoftware.repository.SettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SettingServiceImpl {

    private final SettingRepository settingRepository;

    @Transactional
    public SettingEntity getSettings() {
        Long storeId = TenantConfig.getStoreId();

        // SINKRONISASI V9.0: Cari berdasarkan storeId
        return settingRepository.findByStoreId(storeId).orElseGet(() -> {
            SettingEntity defaultSet = SettingEntity.builder()
                    .storeId(storeId)
                    .storeName("ZiroShop")
                    .defaultFloatAmount(new BigDecimal("100000"))
                    .currencySymbol("Rp")
                    .taxRate(new BigDecimal("11"))
                    .serviceRate(new BigDecimal("5"))
                    .build();
            return settingRepository.save(defaultSet);
        });
    }

    @Transactional
    public SettingEntity updateSettings(SettingEntity newSettings) {
        SettingEntity existing = getSettings();
        existing.setStoreName(newSettings.getStoreName());
        existing.setDefaultFloatAmount(newSettings.getDefaultFloatAmount());
        existing.setTaxRate(newSettings.getTaxRate());
        existing.setServiceRate(newSettings.getServiceRate());

        return settingRepository.save(existing);
    }
}