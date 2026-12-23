package com.caperie.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ConfirmPaymentRequest(@NotBlank @Size(max = 100) String paymentKey, @NotBlank String orderNumber,
                                    @Positive int amount) {
}
