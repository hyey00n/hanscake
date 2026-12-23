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

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateOrderResponse create(@LoginMember Long memberId,
                                      @RequestHeader("Idempotency-Key") UUID idempotencyKey,
                                      @Valid @RequestBody CreateOrderRequest request) {
        return new CreateOrderResponse(orderService.create(memberId, idempotencyKey.toString(), request));
    }

    @GetMapping("/{orderNumber}")
    public OrderResponse find(@LoginMember Long memberId, @PathVariable String orderNumber) {
        return orderService.find(memberId, orderNumber);
    }

    @GetMapping
    public OrderPageResponse findAll(@LoginMember Long memberId, @RequestParam(defaultValue = "0") @Min(0) int page) {
        return orderService.findAll(memberId, page);
    }

    @PostMapping("/{orderNumber}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@LoginMember Long memberId, @PathVariable String orderNumber) {
        orderService.cancel(memberId, orderNumber);
    }

    public record CreateOrderResponse(String orderNumber) {
    }
}
