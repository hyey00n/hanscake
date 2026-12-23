package com.caperie.product;

public record ProductSummaryResponse(Long id, String brand, String name, String category, String badge,
                                     int originalPrice, int price, String imageName, String color, boolean soldOut) {

    static ProductSummaryResponse from(Product product) {
        return new ProductSummaryResponse(product.getId(), product.getBrand().getName(), product.getName(),
                product.getCategory(), product.getBadge(), product.getOriginalPrice(), product.getBasePrice(),
                product.getImageName(), product.getColor(), product.isSoldOut());
    }
}
