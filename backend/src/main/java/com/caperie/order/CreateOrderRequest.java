package com.caperie.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

/** 가격은 받지 않는다. 금액은 서버가 DB의 가격으로 계산한다. */
public record CreateOrderRequest(@NotEmpty Set<Long> cartItemIds, @NotNull @Valid Delivery delivery) {
}
