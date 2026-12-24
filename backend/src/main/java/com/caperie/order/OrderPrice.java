package com.caperie.order;

/** 상품 금액으로 배송비와 총 금액을 계산한다. 5만 원 이상이면 무료배송, 아니면 3,000원이다. */
public record OrderPrice(int itemsAmount, int deliveryFee, int totalAmount) {

    private static final int FREE_DELIVERY_AMOUNT = 50_000;
    private static final int DELIVERY_FEE = 3_000;

    public static OrderPrice of(int itemsAmount) {
        int deliveryFee = itemsAmount >= FREE_DELIVERY_AMOUNT ? 0 : DELIVERY_FEE;
        return new OrderPrice(itemsAmount, deliveryFee, itemsAmount + deliveryFee);
    }
}
