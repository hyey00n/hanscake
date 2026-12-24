package com.caperie.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** 성공한 결제 기록. 주문 하나에 한 건만 저장된다. */
@Entity
public class Payment {

    // 번호는 저장할 때 DB 가 자동으로 붙여 준다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private String paymentKey;
    private int amount;
    private Instant approvedAt;

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected Payment() {
    }

    public Payment(Long orderId, String paymentKey, int amount) {
        this.orderId = orderId;
        this.paymentKey = paymentKey;
        this.amount = amount;
        this.approvedAt = Instant.now();
    }
}
