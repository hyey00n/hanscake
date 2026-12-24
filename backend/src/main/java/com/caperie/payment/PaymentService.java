package com.caperie.payment;

import com.caperie.common.error.BusinessException;
import org.springframework.stereotype.Service;

/** 결제 순서를 정한다: 결제 시작 → 결제사에 요청 → 성공 또는 거절 기록. */
@Service
public class PaymentService {

    private final PaymentRecorder paymentRecorder;
    private final PaymentGateway paymentGateway;

    public PaymentService(PaymentRecorder paymentRecorder, PaymentGateway paymentGateway) {
        this.paymentRecorder = paymentRecorder;
        this.paymentGateway = paymentGateway;
    }

    /** 결제하기. 결제사의 답이 늦을 수 있어서 이 메서드 전체를 트랜잭션으로 묶지 않는다. */
    public void confirm(Long memberId, ConfirmPaymentRequest request) {
        Long orderId = paymentRecorder.start(memberId, request);
        try {
            paymentGateway.approve(request.paymentKey(), request.orderNumber(), request.amount());
        } catch (BusinessException e) {
            // 결제사가 거절하면 주문을 결제 대기로 되돌리고 오류를 알린다.
            paymentRecorder.decline(orderId);
            throw e;
        }
        // 다른 오류가 나면 이 줄까지 오지 않는다. 돈이 나갔을 수도 있어서 "결제 중"으로 남겨 둔다.
        paymentRecorder.complete(orderId, request);
    }
}
