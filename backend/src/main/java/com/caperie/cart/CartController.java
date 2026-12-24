package com.caperie.cart;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import com.caperie.auth.LoginMember;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 장바구니 요청을 받는 곳. 회원 번호는 화면이 보낸 값이 아니라 토큰에서 꺼낸다. */
@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // 내 장바구니 보기.
    @GetMapping
    public CartResponse find(@LoginMember Long memberId) {
        return cartService.find(memberId);
    }

    // 담기. NO_CONTENT(204)는 "성공했고 돌려줄 내용은 없다"는 뜻이다.
    @PostMapping("/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(@LoginMember Long memberId, @Valid @RequestBody AddCartItemRequest request) {
        cartService.add(memberId, request);
    }

    // 수량 바꾸기. @PathVariable 은 주소의 {itemId} 자리에 온 값이다.
    @PatchMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeQuantity(@LoginMember Long memberId, @PathVariable Long itemId,
                               @Valid @RequestBody ChangeQuantityRequest request) {
        cartService.changeQuantity(memberId, itemId, request.quantity());
    }

    // 빼기.
    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@LoginMember Long memberId, @PathVariable Long itemId) {
        cartService.remove(memberId, itemId);
    }
}
