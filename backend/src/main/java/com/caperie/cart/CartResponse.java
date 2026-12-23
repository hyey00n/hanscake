package com.caperie.cart;

import com.caperie.order.OrderPrice;
import com.caperie.product.Product;
import com.caperie.product.ProductOption;
import java.util.List;

public record CartResponse(List<Item> items, OrderPrice price) {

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

    static CartResponse from(List<CartItem> cartItems) {
        int itemsAmount = cartItems.stream().mapToInt(CartItem::amount).sum();
        return new CartResponse(cartItems.stream().map(Item::from).toList(), OrderPrice.of(itemsAmount));
    }
}
