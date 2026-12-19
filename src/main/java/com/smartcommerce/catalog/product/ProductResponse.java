package com.smartcommerce.catalog.product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String sku,
        Long categoryId,
        String categoryName
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getSku(),
                p.getCategory().getId(),
                p.getCategory().getName()
        );
    }
}
