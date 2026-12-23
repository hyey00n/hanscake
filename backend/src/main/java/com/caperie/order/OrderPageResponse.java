package com.caperie.order;

import java.util.List;

public record OrderPageResponse(List<OrderResponse> orders, boolean hasNext) {
}
