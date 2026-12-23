package com.caperie.product;

import java.util.List;

public record ProductDetailResponse(Long id, String brand, String name, String subtitle, String description,
                                    String category, String badge, int originalPrice, int price, String imageName,
                                    String storageInfo, String deliveryInfo, List<Option> options) {

    public record Option(Long id, String size, String serves, int price, boolean soldOut) {
    }

    static ProductDetailResponse from(Product p) {
        List<Option> options = p.getOptions().stream()
                .map(o -> new Option(o.getId(), o.getSize(), o.getServes(), o.getPrice(), o.getStock() == 0))
                .toList();
        return new ProductDetailResponse(p.getId(), p.getBrand().getName(), p.getName(), p.getSubtitle(),
                p.getDescription(), p.getCategory(), p.getBadge(), p.getOriginalPrice(), p.getBasePrice(),
                p.getImageName(), p.getStorageInfo(), p.getDeliveryInfo(), options);
    }
}
