package com.caperie.payment;

import org.springframework.data.jpa.repository.JpaRepository;

/** 결제 표를 다루는 곳. 저장과 조회 같은 기본 기능은 JpaRepository 가 이미 가지고 있다. */
public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
