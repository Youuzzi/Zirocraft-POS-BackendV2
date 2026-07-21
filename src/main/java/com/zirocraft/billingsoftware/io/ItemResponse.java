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
public class ItemResponse {
    private String itemId;
    private String sku;
    private String barcode;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private String categoryId;
    private String categoryName;
    private String description;
    private String imageUrl;
    private String status;
    private String createdAt;
    private String updatedAt;
}