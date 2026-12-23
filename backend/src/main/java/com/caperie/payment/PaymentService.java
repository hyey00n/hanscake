package com.caperie.payment;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.order.Order;
import com.caperie.order.OrderRepository;
import com.caperie.order.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository,
                          PaymentGateway paymentGateway) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public void confirm(Long memberId, ConfirmPaymentRequest request) {
        Order order = orderRepository.findByOrderNumberAndMemberId(request.orderNumber(), memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        // 브라우저가 보낸 금액은 바뀔 수 있으므로 승인하기 전에 주문 금액과 비교한다.
        if (order.getTotalAmount() != request.amount()) {
            throw new BusinessException(ErrorCode.AMOUNT_MISMATCH);
        }
        if (orderRepository.changeStatus(order.getId(), OrderStatus.PENDING, OrderStatus.PAID) == 0) {
            throw new BusinessException(ErrorCode.CANNOT_PAY);
        }
        paymentGateway.approve(request.paymentKey(), request.orderNumber(), request.amount());
        paymentRepository.save(new Payment(order.getId(), request.paymentKey(), request.amount()));
    }
}
