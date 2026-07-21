package com.zirocraft.billingsoftware.io;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ItemRequest {

    @NotBlank(message = "Nama produk wajib diisi")
    private String name;

    // FIX: Tambahkan sku dan barcode agar Service tidak merah
    private String sku;
    private String barcode;

    @NotNull(message = "Harga tidak boleh kosong")
    @Min(value = 0, message = "Harga tidak boleh minus")
    private BigDecimal price;

    @NotBlank(message = "Kategori wajib dipilih")
    private String categoryId;

    private String description;

    @NotNull(message = "Stok awal wajib diisi")
    private Integer stock;
}