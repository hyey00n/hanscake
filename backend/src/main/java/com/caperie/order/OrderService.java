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

/** 주문하기, 보기, 취소를 맡는다. */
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

    /** 주문하기. 같은 키로 다시 요청하면 새로 만들지 않고 처음 만든 주문번호를 돌려준다. */
    public String create(Long memberId, String idempotencyKey, CreateOrderRequest request) {
        return findOrderNumber(memberId, idempotencyKey).orElseGet(() -> {
            try {
                return orderCreator.create(memberId, idempotencyKey, request);
            } catch (RuntimeException e) {
                // 같은 요청이 동시에 와서 다른 쪽이 먼저 성공했다면 그 주문번호를 돌려준다.
                // 그런 주문이 없으면 진짜 실패이므로 원래 오류를 그대로 알린다.
                return findOrderNumber(memberId, idempotencyKey).orElseThrow(() -> e);
            }
        });
    }

    /** 주문 하나 보기. 남의 주문이면 "없는 주문"이라고 답한다. */
    // 내 주문 목록을 10건씩 보여 준다.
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

    /** 결제하기 전의 주문을 취소하고, 뺐던 재고를 다시 더한다. */
    @Transactional
    public void cancel(Long memberId, String orderNumber) {
        Order order = orderRepository.findByOrderNumberAndMemberId(orderNumber, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        List<StockItem> stockItems = order.getItems().stream()
                .map(item -> new StockItem(item.getProductOptionId(), item.getQuantity()))
                .toList();
        // 취소를 두 번 눌러도 상태를 실제로 바꾼 요청 하나만 재고를 되돌린다.
        if (orderRepository.changeStatus(order.getId(), OrderStatus.PENDING, OrderStatus.CANCELED) == 0) {
            throw new BusinessException(ErrorCode.CANNOT_CANCEL);
        }
        stockService.increaseAll(stockItems);
    }

    // 같은 키로 만든 주문이 있으면 주문번호를 돌려준다.
    private Optional<String> findOrderNumber(Long memberId, String idempotencyKey) {
        return orderRepository.findByMemberIdAndIdempotencyKey(memberId, idempotencyKey).map(Order::getOrderNumber);
    }
}
