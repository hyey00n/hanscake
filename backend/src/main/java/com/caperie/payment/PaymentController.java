package com.caperie.payment;

import com.caperie.auth.LoginMember;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/v1/payments/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@LoginMember Long memberId, @Valid @RequestBody ConfirmPaymentRequest request) {
        paymentService.confirm(memberId, request);
    }
}
