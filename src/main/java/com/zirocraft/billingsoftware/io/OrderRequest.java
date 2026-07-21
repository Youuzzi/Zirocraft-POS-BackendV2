package com.zirocraft.billingsoftware.io;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderRequest {
    private String customerName;
    private String tableNumber;

    @NotNull(message = "Total Amount tidak boleh kosong")
    @Min(value = 0, message = "Total tidak boleh minus")
    private BigDecimal totalAmount;

    @NotBlank(message = "Tipe pembayaran wajib diisi")
    private String paymentType;

    private String idempotencyKey;
    private String terminalId;

    @NotEmpty(message = "Keranjang belanja tidak boleh kosong")
    @Valid // Validasi item di dalam list
    private List<CartItem> items;

    @Data
    public static class CartItem {
        @NotBlank(message = "Item ID wajib dikirim")
        private String itemId;

        @NotBlank(message = "Nama item wajib ada")
        private String name;

        @NotNull(message = "Harga tidak boleh kosong")
        private BigDecimal price;

        @NotNull(message = "Quantity tidak boleh kosong")
        @Min(value = 1, message = "Quantity minimal 1")
        private Integer qty;
    }
}