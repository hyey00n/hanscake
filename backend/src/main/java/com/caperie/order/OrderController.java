package com.caperie.order;

import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import com.caperie.auth.LoginMember;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 주문 요청을 받는 곳. 모두 로그인해야 쓸 수 있다. */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 주문하기. Idempotency-Key 헤더는 같은 주문이 두 번 만들어지지 않게 하는 표시다.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateOrderResponse create(@LoginMember Long memberId,
                                      @RequestHeader("Idempotency-Key") UUID idempotencyKey,
                                      @Valid @RequestBody CreateOrderRequest request) {
        return new CreateOrderResponse(orderService.create(memberId, idempotencyKey.toString(), request));
    }

    // 주문 하나 자세히 보기.
    @GetMapping("/{orderNumber}")
    public OrderResponse find(@LoginMember Long memberId, @PathVariable String orderNumber) {
        return orderService.find(memberId, orderNumber);
    }

    // 내 주문 목록. page 는 0부터 시작하고, 보내지 않으면 0이다.
    @GetMapping
    public OrderPageResponse findAll(@LoginMember Long memberId, @RequestParam(defaultValue = "0") @Min(0) int page) {
        return orderService.findAll(memberId, page);
    }

    // 주문 취소. 결제하기 전에만 할 수 있다.
    @PostMapping("/{orderNumber}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@LoginMember Long memberId, @PathVariable String orderNumber) {
        orderService.cancel(memberId, orderNumber);
    }

    public record CreateOrderResponse(String orderNumber) {
    }
}
