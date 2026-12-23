package com.caperie.cart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.member.Member;
import com.caperie.member.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CartServiceTest {

    @Autowired
    CartService cartService;

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    MemberRepository memberRepository;

    Long memberId;

    @BeforeEach
    void setUp() {
        memberId = memberRepository.save(new Member("cart@example.com", "hash", "회원")).getId();
    }

    @AfterEach
    void cleanUp() {
        cartItemRepository.deleteAll();
        memberRepository.deleteAll();
    }

    @Test
    void 같은_옵션을_다시_담으면_수량을_더한다() {
        cartService.add(memberId, new AddCartItemRequest(1L, 1));
        cartService.add(memberId, new AddCartItemRequest(1L, 2));

        assertThat(cartItemRepository.findByMemberIdOrderById(memberId))
                .singleElement().extracting(CartItem::getQuantity).isEqualTo(3);
    }

    @Test
    void 없는_옵션은_담을_수_없다() {
        assertThatThrownBy(() -> cartService.add(memberId, new AddCartItemRequest(9999L, 1)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.OPTION_NOT_FOUND));
    }
}
