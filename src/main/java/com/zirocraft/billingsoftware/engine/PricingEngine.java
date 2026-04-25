package com.zirocraft.billingsoftware.engine;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Component
public class PricingEngine {

    public Map<String, BigDecimal> calculate(BigDecimal subTotal) {
        // Financial Integrity 19,4
        BigDecimal sc = subTotal.multiply(new BigDecimal("0.05")).setScale(4, RoundingMode.HALF_UP);
        BigDecimal ta = subTotal.add(sc).multiply(new BigDecimal("0.11")).setScale(4, RoundingMode.HALF_UP);
        BigDecimal totalKotor = subTotal.add(sc).add(ta);

        // Industrial Rounding 500 Logic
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