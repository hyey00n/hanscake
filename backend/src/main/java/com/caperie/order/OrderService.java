package com.caperie.order;

import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderCreator orderCreator;
    private final OrderRepository orderRepository;

    public OrderService(OrderCreator orderCreator, OrderRepository orderRepository) {
        this.orderCreator = orderCreator;
        this.orderRepository = orderRepository;
    }

    /** 같은 키로 다시 요청하면 새로 만들지 않고 처음 만든 주문번호를 돌려준다. */
    public String create(Long memberId, String idempotencyKey, CreateOrderRequest request) {
        return findOrderNumber(memberId, idempotencyKey).orElseGet(() -> {
            try {
                return orderCreator.create(memberId, idempotencyKey, request);
            } catch (RuntimeException e) {
                // 동시에 온 같은 요청이 먼저 성공했다면 그 주문을 돌려주고, 아니면 원래 오류를 알린다.
                return findOrderNumber(memberId, idempotencyKey).orElseThrow(() -> e);
            }
        });
    }

    private Optional<String> findOrderNumber(Long memberId, String idempotencyKey) {
        return orderRepository.findByMemberIdAndIdempotencyKey(memberId, idempotencyKey).map(Order::getOrderNumber);
    }
}
