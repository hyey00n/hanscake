package com.caperie.order;

import java.time.Instant;
import java.util.List;

public record OrderResponse(String orderNumber, OrderStatus status, Instant createdAt, Delivery delivery,
                            OrderPrice price, List<Item> items) {

    public record Item(String name, String size, int unitPrice, int quantity) {
    }

    static OrderResponse from(Order order) {
        List<Item> items = order.getItems().stream()
                .map(i -> new Item(i.getProductName(), i.getOptionSize(), i.getUnitPrice(), i.getQuantity()))
                .toList();
        return new OrderResponse(order.getOrderNumber(), order.getStatus(), order.getCreatedAt(), order.getDelivery(),
                new OrderPrice(order.getItemsAmount(), order.getDeliveryFee(), order.getTotalAmount()), items);
    }
}
