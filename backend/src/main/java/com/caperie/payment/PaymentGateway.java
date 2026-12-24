package com.caperie.payment;

/** 결제사와 연결하는 자리. 진짜 결제사를 붙일 때는 이 인터페이스를 구현한 클래스만 바꾸면 된다. */
public interface PaymentGateway {

    /** 결제를 요청한다. 거절되면 PAYMENT_DECLINED 오류를 던진다. 다른 오류면 돈이 나갔는지 알 수 없는 상태로 본다. */
    void approve(String paymentKey, String orderNumber, int amount);
}
