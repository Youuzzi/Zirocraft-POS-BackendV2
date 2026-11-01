package com.zirocraft.billingsoftware.io;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RecipeMapRequest {

    @NotBlank(message = "Item ID wajib diisi")
    private String itemId;

    @NotEmpty(message = "Daftar bahan tidak boleh kosong")
    @Valid
    private List<Line> ingredients;

    @Data
    public static class Line {

        @NotBlank(message = "Bahan wajib dipilih")
        private String ingredientItemId;

        @NotNull(message = "Jumlah bahan wajib diisi")
        @DecimalMin(value = "0.0001", message = "Jumlah bahan harus lebih dari 0")
        private BigDecimal quantityRequired;

        @Size(max = 20, message = "Satuan maksimal 20 karakter")
        private String unit;
    }
}