package com.caperie.cart;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.product.ProductOption;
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
        ProductOption option = productOptionRepository.findById(request.optionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.OPTION_NOT_FOUND));
        cartItemRepository.findByMemberIdAndProductOptionId(memberId, option.getId())
                .ifPresentOrElse(item -> item.addQuantity(request.quantity()),
                        () -> cartItemRepository.save(new CartItem(memberId, option, request.quantity())));
    }
}
