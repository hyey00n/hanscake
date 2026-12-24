package com.caperie.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** 수량을 바꿀 때 받는 값. 1~99개만 받는다. */
public record ChangeQuantityRequest(@Min(1) @Max(99) int quantity) {
}
