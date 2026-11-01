package com.zirocraft.billingsoftware.io;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeLineResponse {
    private String ingredientItemId;
    private String ingredientName;
    private BigDecimal quantityRequired;
    private String unit;
}