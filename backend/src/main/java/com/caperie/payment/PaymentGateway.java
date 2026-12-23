package com.caperie.payment;

/** 외부 결제사 연동 지점. 실제 결제사를 붙일 때 구현체만 바꾼다. */
public interface PaymentGateway {

    /** 거절되면 PAYMENT_DECLINED를 던진다. 그 밖의 예외는 승인 여부를 알 수 없는 상태로 본다. */
    void approve(String paymentKey, String orderNumber, int amount);
}
