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

/** 주문 한 건을 만든다. 실패했을 때 OrderService 가 기존 주문을 다시 찾아볼 수 있도록 클래스를 나눴다. */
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

    /** 재고 빼기, 주문 저장, 장바구니 비우기를 하나로 묶는다. 하나라도 실패하면 모두 없던 일이 된다(트랜잭션). */
    @Transactional
    public String create(Long memberId, String idempotencyKey, CreateOrderRequest request) {
        // 내 장바구니에서 고른 항목을 가져온다. 개수가 다르면 없는 항목이 섞인 것이다.
        List<CartItem> cartItems = cartItemRepository.findByMemberIdAndIdIn(memberId, request.cartItemIds());
        if (cartItems.size() != request.cartItemIds().size()) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND);
        }
        // 재고에서 뺄 목록(옵션 번호, 수량)을 만든다.
        List<StockItem> stockItems = cartItems.stream()
                .map(item -> new StockItem(item.getProductOption().getId(), item.getQuantity()))
                .toList();
        // 금액은 여기서 DB 의 가격으로 계산한다.
        Order order = new Order(memberId, idempotencyKey, request.delivery(),
                OrderPrice.of(cartItems.stream().mapToInt(CartItem::amount).sum()));
        cartItems.forEach(item -> order.addItem(item.getProductOption(), item.getQuantity()));

        // 반드시 재고부터 뺀다. 주문을 먼저 저장하면 두 주문이 서로를 끝없이 기다리는 일(데드락)이 생길 수 있다.
        stockService.decreaseAll(stockItems);
        orderRepository.save(order);
        // 장바구니에서 지운 개수가 다르면 다른 주문이 먼저 가져간 것이므로 전부 되돌린다.
        if (cartItemRepository.deleteMine(memberId, request.cartItemIds()) != cartItems.size()) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND);
        }
        return order.getOrderNumber();
    }
}
