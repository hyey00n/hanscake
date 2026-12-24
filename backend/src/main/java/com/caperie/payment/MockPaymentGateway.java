package com.caperie.payment;

import org.springframework.stereotype.Component;

/** 연습용 가짜 결제. 항상 성공하고 실제 돈은 나가지 않는다. */
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public void approve(String paymentKey, String orderNumber, int amount) {
    }
}
