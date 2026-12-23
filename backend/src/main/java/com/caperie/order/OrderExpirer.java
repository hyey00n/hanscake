package com.caperie.order;

import com.caperie.common.error.BusinessException;
import java.time.Duration;
import java.time.Instant;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 결제하지 않은 주문이 재고를 계속 잡고 있지 않도록 취소한다. */
@Component
@EnableScheduling
public class OrderExpirer {

    private static final Duration PAYMENT_LIMIT = Duration.ofMinutes(30);

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderExpirer(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT1M")
    public void expire() {
        Instant limit = Instant.now().minus(PAYMENT_LIMIT);
        for (Order order : orderRepository.findTop100ByStatusAndCreatedAtBeforeOrderById(OrderStatus.PENDING, limit)) {
            try {
                orderService.cancel(order.getMemberId(), order.getOrderNumber());
            } catch (BusinessException e) {
                // 그사이 결제를 시작했거나 직접 취소한 주문은 건너뛴다.
            }
        }
    }
}
