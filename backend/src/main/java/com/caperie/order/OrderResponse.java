package com.caperie.order;

import java.time.Instant;
import java.util.List;

/** 주문 내역 화면에 돌려주는 값. */
public record OrderResponse(String orderNumber, OrderStatus status, Instant createdAt, Delivery delivery,
                            OrderPrice price, List<Item> items) {

    public record Item(String name, String size, int unitPrice, int quantity) {
    }

    // DB 에서 꺼낸 주문을 화면에 보낼 모양으로 바꾼다.
    static OrderResponse from(Order order) {
        List<Item> items = order.getItems().stream()
                .map(i -> new Item(i.getProductName(), i.getOptionSize(), i.getUnitPrice(), i.getQuantity()))
                .toList();
        return new OrderResponse(order.getOrderNumber(), order.getStatus(), order.getCreatedAt(), order.getDelivery(),
                new OrderPrice(order.getItemsAmount(), order.getDeliveryFee(), order.getTotalAmount()), items);
    }
}
