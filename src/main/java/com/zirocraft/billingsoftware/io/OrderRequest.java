package com.zirocraft.billingsoftware.io;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderRequest {
    private String customerName;
    private String tableNumber;
    private BigDecimal totalAmount;
    private String paymentType;
    private String idempotencyKey;

    // --- TAMBAHAN SPRINT LOG AUDIT ---
    private String terminalId; // Nama/ID Mesin Kasir (misal: TERM-A1)

    private List<CartItem> items;

    @Data
    public static class CartItem {
        private String itemId; // FIX TAHAP 2: Kirim ID dari frontend
        private String name;
        private BigDecimal price;
        private Integer qty;
    }
}