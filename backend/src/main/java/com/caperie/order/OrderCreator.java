package com.caperie.order;

import com.caperie.cart.CartItem;
import com.caperie.cart.CartItemRepository;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.product.StockItem;
import com.caperie.product.StockService;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 주문 한 건을 만드는 트랜잭션. 실패한 뒤 새 트랜잭션에서 기존 주문을 찾을 수 있도록 OrderService와 나눈다. */
@Component
class OrderCreator {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final StockService stockService;

    OrderCreator(OrderRepository orderRepository, CartItemRepository cartItemRepository,
                 StockService stockService) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.stockService = stockService;
    }

    /** 주문 저장, 재고 차감, 장바구니 비우기를 한 트랜잭션으로 묶는다. */
    @Transactional
    public String create(Long memberId, String idempotencyKey, CreateOrderRequest request) {
        List<CartItem> cartItems = cartItemRepository.findByMemberIdAndIdIn(memberId, request.cartItemIds());
        if (cartItems.size() != request.cartItemIds().size()) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND);
        }
        List<StockItem> stockItems = cartItems.stream()
                .map(item -> new StockItem(item.getProductOption().getId(), item.getQuantity()))
                .toList();
        Order order = new Order(memberId, idempotencyKey, request.delivery(),
                OrderPrice.of(cartItems.stream().mapToInt(CartItem::amount).sum()));
        cartItems.forEach(item -> order.addItem(item.getProductOption(), item.getQuantity()));

        // order_item을 먼저 저장하면 FK 검사가 옵션 행에 공유 락을 걸어 데드락이 난다. 재고부터 차감한다.
        stockService.decreaseAll(stockItems);
        orderRepository.save(order);
        // 다른 주문이 먼저 가져간 항목이 있으면 전체를 되돌린다.
        if (cartItemRepository.deleteMine(memberId, request.cartItemIds()) != cartItems.size()) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND);
        }
        return order.getOrderNumber();
    }
}
