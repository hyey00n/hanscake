package com.caperie.payment;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.order.Order;
import com.caperie.order.OrderRepository;
import com.caperie.order.OrderStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 결제 앞뒤의 DB 작업. 각각 짧은 트랜잭션으로 끝내 결제사를 기다리는 동안 커넥션을 쥐지 않는다. */
@Component
class PaymentRecorder {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    PaymentRecorder(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    /** 주문을 결제 중으로 선점한다. 그동안 취소나 다른 결제는 할 수 없다. */
    @Transactional
    public Long start(Long memberId, ConfirmPaymentRequest request) {
        Order order = orderRepository.findByOrderNumberAndMemberId(request.orderNumber(), memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        // 브라우저가 보낸 금액은 바뀔 수 있으므로 승인하기 전에 주문 금액과 비교한다.
        if (order.getTotalAmount() != request.amount()) {
            throw new BusinessException(ErrorCode.AMOUNT_MISMATCH);
        }
        change(order.getId(), OrderStatus.PENDING, OrderStatus.PAYING);
        return order.getId();
    }

    @Transactional
    public void complete(Long orderId, ConfirmPaymentRequest request) {
        change(orderId, OrderStatus.PAYING, OrderStatus.PAID);
        paymentRepository.save(new Payment(orderId, request.paymentKey(), request.amount()));
    }

    @Transactional
    public void decline(Long orderId) {
        change(orderId, OrderStatus.PAYING, OrderStatus.PENDING);
    }

    private void change(Long orderId, OrderStatus from, OrderStatus to) {
        if (orderRepository.changeStatus(orderId, from, to) == 0) {
            throw new BusinessException(ErrorCode.CANNOT_PAY);
        }
    }
}
