package com.caperie.payment;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.order.Order;
import com.caperie.order.OrderRepository;
import com.caperie.order.OrderStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 결제 앞뒤로 DB 에 기록하는 일. 결제사의 답을 기다리는 동안 DB 연결을 붙잡고 있지 않도록 짧게 나눴다. */
@Component
class PaymentRecorder {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    PaymentRecorder(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    /** 결제 시작: 주문을 "결제 중"으로 바꾼다. 그동안에는 취소하거나 한 번 더 결제할 수 없다. */
    @Transactional
    public Long start(Long memberId, ConfirmPaymentRequest request) {
        Order order = orderRepository.findByOrderNumberAndMemberId(request.orderNumber(), memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        // 화면에서 보낸 금액은 누가 고쳤을 수도 있다. 결제하기 전에 주문 금액과 같은지 확인한다.
        if (order.getTotalAmount() != request.amount()) {
            throw new BusinessException(ErrorCode.AMOUNT_MISMATCH);
        }
        change(order.getId(), OrderStatus.PENDING, OrderStatus.PAYING);
        return order.getId();
    }

    // 결제 성공: "결제 완료"로 바꾸고 결제 기록을 남긴다.
    @Transactional
    public void complete(Long orderId, ConfirmPaymentRequest request) {
        change(orderId, OrderStatus.PAYING, OrderStatus.PAID);
        paymentRepository.save(new Payment(orderId, request.paymentKey(), request.amount()));
    }

    // 결제 거절: "결제 대기"로 되돌려서 다시 결제할 수 있게 한다.
    @Transactional
    public void decline(Long orderId) {
        change(orderId, OrderStatus.PAYING, OrderStatus.PENDING);
    }

    // 상태를 바꾼다. 바뀐 것이 없으면(0) 결제할 수 없는 주문이다.
    private void change(Long orderId, OrderStatus from, OrderStatus to) {
        if (orderRepository.changeStatus(orderId, from, to) == 0) {
            throw new BusinessException(ErrorCode.CANNOT_PAY);
        }
    }
}
