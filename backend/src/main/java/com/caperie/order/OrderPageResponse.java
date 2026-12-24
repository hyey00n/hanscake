package com.caperie.order;

import java.util.List;

/** 주문 목록 한 페이지. hasNext 가 true 면 다음 페이지가 더 있다. */
public record OrderPageResponse(List<OrderResponse> orders, boolean hasNext) {
}
