package com.caperie.order;

/** 주문 상태: PENDING(결제 대기), PAYING(결제 중), PAID(결제 완료), CANCELED(취소됨). */
public enum OrderStatus {
    PENDING, PAYING, PAID, CANCELED
}
