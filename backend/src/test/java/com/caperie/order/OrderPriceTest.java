package com.caperie.order;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OrderPriceTest {

    @Test
    void 오만원부터_배송비가_무료다() {
        assertThat(OrderPrice.of(49_999)).isEqualTo(new OrderPrice(49_999, 3_000, 52_999));
        assertThat(OrderPrice.of(50_000)).isEqualTo(new OrderPrice(50_000, 0, 50_000));
    }
}
