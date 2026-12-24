package com.caperie.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** 장바구니에 담을 때 받는 값. optionId 는 사이즈 옵션 번호이고, 수량은 1~99개만 받는다. */
public record AddCartItemRequest(@NotNull Long optionId, @Min(1) @Max(99) int quantity) {
}
