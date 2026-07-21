package com.zirocraft.billingsoftware.engine;

import com.zirocraft.billingsoftware.entity.SettingEntity;
import com.zirocraft.billingsoftware.service.impl.SettingServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class PricingEngine {

    private final SettingServiceImpl settingService;

    public Map<String, BigDecimal> calculate(BigDecimal subTotal) {
        SettingEntity settings = settingService.getSettings();

        BigDecimal taxMultiplier = settings.getTaxRate() != null ?
                settings.getTaxRate().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        // FIX SINKRONISASI: Ganti ke getServiceRate()
        BigDecimal serviceMultiplier = settings.getServiceRate() != null ?
                settings.getServiceRate().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        BigDecimal sc = subTotal.multiply(serviceMultiplier).setScale(4, RoundingMode.HALF_UP);
        BigDecimal ta = subTotal.add(sc).multiply(taxMultiplier).setScale(4, RoundingMode.HALF_UP);
        BigDecimal totalKotor = subTotal.add(sc).add(ta);

        BigDecimal grandTotal = totalKotor.divide(new BigDecimal("500"), 0, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("500")).setScale(4, RoundingMode.HALF_UP);

        BigDecimal rounding = grandTotal.subtract(totalKotor);

        Map<String, BigDecimal> result = new HashMap<>();
        result.put("sc", sc);
        result.put("ta", ta);
        result.put("rnd", rounding);
        result.put("gt", grandTotal);
        return result;
    }
}