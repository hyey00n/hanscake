package com.caperie.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** 결제할 때 받는 값: 결제 키, 주문번호, 금액. */
public record ConfirmPaymentRequest(@NotBlank @Size(max = 100) String paymentKey, @NotBlank String orderNumber,
                                    @Positive int amount) {
}
