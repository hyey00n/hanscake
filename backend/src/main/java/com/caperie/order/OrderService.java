package com.caperie.order;

import java.util.List;
import com.caperie.product.StockItem;
import com.caperie.product.StockService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private static final int PAGE_SIZE = 10;

    private final OrderCreator orderCreator;
    private final OrderRepository orderRepository;
    private final StockService stockService;

    public OrderService(OrderCreator orderCreator, OrderRepository orderRepository, StockService stockService) {
        this.orderCreator = orderCreator;
        this.orderRepository = orderRepository;
        this.stockService = stockService;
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

    /** 주문번호를 알아도 본인 주문이 아니면 없는 것으로 응답한다. */
    @Transactional(readOnly = true)
    public OrderResponse find(Long memberId, String orderNumber) {
        return orderRepository.findByOrderNumberAndMemberId(orderNumber, memberId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public OrderPageResponse findAll(Long memberId, int page) {
        Slice<Order> orders = orderRepository.findByMemberIdOrderByIdDesc(memberId, PageRequest.of(page, PAGE_SIZE));
        return new OrderPageResponse(orders.map(OrderResponse::from).getContent(), orders.hasNext());
    }

    /** 결제 전 주문을 취소하고 재고를 되돌린다. */
    @Transactional
    public void cancel(Long memberId, String orderNumber) {
        Order order = orderRepository.findByOrderNumberAndMemberId(orderNumber, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        List<StockItem> stockItems = order.getItems().stream()
                .map(item -> new StockItem(item.getProductOptionId(), item.getQuantity()))
                .toList();
        // 상태를 바꾼 요청만 재고를 되돌린다.
        if (orderRepository.changeStatus(order.getId(), OrderStatus.PENDING, OrderStatus.CANCELED) == 0) {
            throw new BusinessException(ErrorCode.CANNOT_CANCEL);
        }
        stockService.increaseAll(stockItems);
    }

    private Optional<String> findOrderNumber(Long memberId, String idempotencyKey) {
        return orderRepository.findByMemberIdAndIdempotencyKey(memberId, idempotencyKey).map(Order::getOrderNumber);
    }
}
