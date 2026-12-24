package com.caperie.cart;

import com.caperie.order.OrderPrice;
import com.caperie.product.Product;
import com.caperie.product.ProductOption;
import java.util.List;

/** 장바구니 화면에 돌려주는 값: 담은 상품 목록과 금액. */
public record CartResponse(List<Item> items, OrderPrice price) {

    // 상품 한 줄. DB 객체를 그대로 보내지 않고 화면에 필요한 값만 골라 담는다.
    public record Item(Long id, Long productId, Long optionId, String brand, String name, String imageName, String size,
                       String serves, int unitPrice, int quantity, int amount) {

        static Item from(CartItem cartItem) {
            ProductOption option = cartItem.getProductOption();
            Product product = option.getProduct();
            return new Item(cartItem.getId(), product.getId(), option.getId(), product.getBrand().getName(), product.getName(),
                    product.getImageName(), option.getSize(), option.getServes(), option.getPrice(),
                    cartItem.getQuantity(), cartItem.amount());
        }
    }

    // 줄마다의 금액을 모두 더하고, 배송비까지 계산해서 담는다.
    static CartResponse from(List<CartItem> cartItems) {
        int itemsAmount = cartItems.stream().mapToInt(CartItem::amount).sum();
        return new CartResponse(cartItems.stream().map(Item::from).toList(), OrderPrice.of(itemsAmount));
    }
}
