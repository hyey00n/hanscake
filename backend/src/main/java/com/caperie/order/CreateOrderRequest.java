package com.caperie.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

/** 주문할 때 받는 값. 화면에서 온 가격은 믿을 수 없어서 받지 않고, 서버가 DB 의 가격으로 계산한다. */
public record CreateOrderRequest(@NotEmpty Set<Long> cartItemIds, @NotNull @Valid Delivery delivery) {
}
