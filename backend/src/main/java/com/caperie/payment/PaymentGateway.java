package com.caperie.payment;

/** 외부 결제사 연동 지점. 실제 결제사를 붙일 때 구현체만 바꾼다. */
public interface PaymentGateway {

    void approve(String paymentKey, String orderNumber, int amount);
}
