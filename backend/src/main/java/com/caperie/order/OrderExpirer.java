package com.caperie.order;

import com.caperie.common.error.BusinessException;
import java.time.Duration;
import java.time.Instant;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 주문만 하고 결제하지 않으면 재고가 묶여 있게 된다. 30분이 지나면 자동으로 취소한다. */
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

    // 1분마다 저절로 실행된다. PT1M 은 1분이라는 뜻이다.
    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT1M")
    public void expire() {
        // 이 시각보다 먼저 만든 주문이 취소할 대상이다. 한 번에 100건씩 처리한다.
        Instant limit = Instant.now().minus(PAYMENT_LIMIT);
        for (Order order : orderRepository.findTop100ByStatusAndCreatedAtBeforeOrderById(OrderStatus.PENDING, limit)) {
            try {
                orderService.cancel(order.getMemberId(), order.getOrderNumber());
            } catch (BusinessException e) {
                // 그사이 결제를 시작했거나 고객이 직접 취소한 주문이다. 넘어가고 다음 주문을 처리한다.
            }
        }
    }
}
