package com.caperie.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** 승인된 결제. 주문 하나에 한 건만 저장된다. */
@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private String paymentKey;
    private int amount;
    private Instant approvedAt;

    protected Payment() {
    }

    public Payment(Long orderId, String paymentKey, int amount) {
        this.orderId = orderId;
        this.paymentKey = paymentKey;
        this.amount = amount;
        this.approvedAt = Instant.now();
    }
}
