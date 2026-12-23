package com.caperie.cart;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.product.ProductOptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductOptionRepository productOptionRepository;

    public CartService(CartItemRepository cartItemRepository, ProductOptionRepository productOptionRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productOptionRepository = productOptionRepository;
    }

    /** 이미 담은 옵션이면 수량을 더한다. */
    public void add(Long memberId, AddCartItemRequest request) {
        if (!productOptionRepository.existsById(request.optionId())) {
            throw new BusinessException(ErrorCode.OPTION_NOT_FOUND);
        }
        cartItemRepository.addQuantity(memberId, request.optionId(), request.quantity());
    }

    @Transactional(readOnly = true)
    public CartResponse find(Long memberId) {
        return CartResponse.from(cartItemRepository.findByMemberIdOrderById(memberId));
    }

    public void changeQuantity(Long memberId, Long itemId, int quantity) {
        findMine(memberId, itemId).changeQuantity(quantity);
    }

    public void remove(Long memberId, Long itemId) {
        cartItemRepository.delete(findMine(memberId, itemId));
    }

    /** 다른 회원의 항목이면 있는지도 알려주지 않고 없는 것으로 응답한다. */
    private CartItem findMine(Long memberId, Long itemId) {
        return cartItemRepository.findByIdAndMemberId(itemId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));
    }
}
