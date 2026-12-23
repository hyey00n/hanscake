package com.caperie.payment;

import com.caperie.common.error.BusinessException;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentRecorder paymentRecorder;
    private final PaymentGateway paymentGateway;

    public PaymentService(PaymentRecorder paymentRecorder, PaymentGateway paymentGateway) {
        this.paymentRecorder = paymentRecorder;
        this.paymentGateway = paymentGateway;
    }

    /** 외부 호출이 있으므로 이 메서드에는 트랜잭션을 걸지 않는다. */
    public void confirm(Long memberId, ConfirmPaymentRequest request) {
        Long orderId = paymentRecorder.start(memberId, request);
        try {
            paymentGateway.approve(request.paymentKey(), request.orderNumber(), request.amount());
        } catch (BusinessException e) {
            paymentRecorder.decline(orderId);
            throw e;
        }
        // 승인 여부를 알 수 없는 예외면 돈이 나갔을 수 있어 PAYING으로 남겨 둔다.
        paymentRecorder.complete(orderId, request);
    }
}
