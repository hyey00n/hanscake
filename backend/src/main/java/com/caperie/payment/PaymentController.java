package com.caperie.payment;

import com.caperie.auth.LoginMember;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 결제 요청을 받는 곳. */
@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // 결제하기. 성공하면 돌려줄 내용 없이 204 로 답한다.
    @PostMapping("/api/v1/payments/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@LoginMember Long memberId, @Valid @RequestBody ConfirmPaymentRequest request) {
        paymentService.confirm(memberId, request);
    }
}
