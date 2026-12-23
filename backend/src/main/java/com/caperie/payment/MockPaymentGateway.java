package com.caperie.payment;

import org.springframework.stereotype.Component;

/** 항상 승인하는 모의 결제. 실제 돈은 오가지 않는다. */
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public void approve(String paymentKey, String orderNumber, int amount) {
    }
}
