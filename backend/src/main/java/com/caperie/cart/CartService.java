package com.caperie.cart;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.product.ProductOptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 장바구니의 실제 처리를 맡는다. @Transactional 은 중간에 실패하면 DB 를 처음 상태로 되돌린다는 뜻이다. */
@Service
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductOptionRepository productOptionRepository;

    public CartService(CartItemRepository cartItemRepository, ProductOptionRepository productOptionRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productOptionRepository = productOptionRepository;
    }

    /** 담기. 이미 담은 옵션이면 수량을 더한다. */
    public void add(Long memberId, AddCartItemRequest request) {
        if (!productOptionRepository.existsById(request.optionId())) {
            throw new BusinessException(ErrorCode.OPTION_NOT_FOUND);
        }
        cartItemRepository.addQuantity(memberId, request.optionId(), request.quantity());
    }

    // 보기. readOnly 는 읽기만 한다는 뜻이다.
    @Transactional(readOnly = true)
    public CartResponse find(Long memberId) {
        return CartResponse.from(cartItemRepository.findByMemberIdOrderById(memberId));
    }

    // 수량 바꾸기.
    public void changeQuantity(Long memberId, Long itemId, int quantity) {
        findMine(memberId, itemId).changeQuantity(quantity);
    }

    // 빼기.
    public void remove(Long memberId, Long itemId) {
        cartItemRepository.delete(findMine(memberId, itemId));
    }

    /** 내 항목을 찾는다. 남의 항목이면 "없는 상품"이라고 답해서 있는지조차 알려주지 않는다. */
    private CartItem findMine(Long memberId, Long itemId) {
        return cartItemRepository.findByIdAndMemberId(itemId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));
    }
}
