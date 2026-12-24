package com.caperie.product;

/** 상품 목록에 돌려주는 값. 목록에 필요한 것만 담는다. */
public record ProductSummaryResponse(Long id, String brand, String name, String category, String badge,
                                     int originalPrice, int price, String imageName, String color, boolean soldOut) {

    static ProductSummaryResponse from(Product product) {
        return new ProductSummaryResponse(product.getId(), product.getBrand().getName(), product.getName(),
                product.getCategory(), product.getBadge(), product.getOriginalPrice(), product.getBasePrice(),
                product.getImageName(), product.getColor(), product.isSoldOut());
    }
}
