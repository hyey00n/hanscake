package com.caperie.product;

import java.util.List;

/** 상품 상세 화면에 돌려주는 값. */
public record ProductDetailResponse(Long id, String brand, String name, String subtitle, String description,
                                    String category, String badge, int originalPrice, int price, String imageName,
                                    String storageInfo, String deliveryInfo, List<Option> options) {

    // 사이즈 옵션. 재고 개수는 알려주지 않고 품절인지만 알려 준다.
    public record Option(Long id, String size, String serves, int price, boolean soldOut) {
    }

    // DB 에서 꺼낸 상품을 화면에 보낼 모양으로 바꾼다.
    static ProductDetailResponse from(Product p) {
        List<Option> options = p.getOptions().stream()
                .map(o -> new Option(o.getId(), o.getSize(), o.getServes(), o.getPrice(), o.getStock() == 0))
                .toList();
        return new ProductDetailResponse(p.getId(), p.getBrand().getName(), p.getName(), p.getSubtitle(),
                p.getDescription(), p.getCategory(), p.getBadge(), p.getOriginalPrice(), p.getBasePrice(),
                p.getImageName(), p.getStorageInfo(), p.getDeliveryInfo(), options);
    }
}
