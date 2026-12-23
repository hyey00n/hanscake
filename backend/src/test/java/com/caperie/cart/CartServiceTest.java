package com.caperie.cart;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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

    @Test
    void 같은_옵션을_동시에_담아도_수량이_모두_더해진다() throws Exception {
        assertThat(addConcurrently()).containsOnly("OK");
        assertThat(quantity()).isEqualTo(10);

        // 이미 담긴 상태에서도 확인한다.
        assertThat(addConcurrently()).containsOnly("OK");
        assertThat(quantity()).isEqualTo(20);
    }

    private int quantity() {
        return cartItemRepository.findByMemberIdOrderById(memberId).get(0).getQuantity();
    }

    private List<String> addConcurrently() throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(10);
        Callable<String> add = () -> {
            barrier.await();
            try {
                cartService.add(memberId, new AddCartItemRequest(1L, 1));
                return "OK";
            } catch (RuntimeException e) {
                return e.getClass().getSimpleName();
            }
        };
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            List<String> results = executor.invokeAll(Collections.nCopies(10, add)).stream().map(Future::resultNow).toList();
            return results;
        }
    }

    @Test
    void 장바구니_금액을_현재_가격으로_계산한다() {
        cartService.add(memberId, new AddCartItemRequest(1L, 2));

        CartResponse cart = cartService.find(memberId);

        assertThat(cart.items()).singleElement().extracting(CartResponse.Item::name).isEqualTo("딸기 생크림 케이크");
        assertThat(cart.price().totalAmount()).isEqualTo(64000 * 2);
    }

    @Test
    void 담은_상품의_수량을_바꾼다() {
        cartService.add(memberId, new AddCartItemRequest(1L, 1));

        cartService.changeQuantity(memberId, cartService.find(memberId).items().get(0).id(), 5);

        assertThat(quantity()).isEqualTo(5);
    }

    @Test
    void 다른_회원의_장바구니는_바꿀_수_없다() {
        cartService.add(memberId, new AddCartItemRequest(1L, 1));
        Long itemId = cartService.find(memberId).items().get(0).id();

        assertThatThrownBy(() -> cartService.changeQuantity(memberId + 1, itemId, 5))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.CART_ITEM_NOT_FOUND));
        assertThat(quantity()).isEqualTo(1);
    }

    @Test
    void 담은_상품을_삭제한다() {
        cartService.add(memberId, new AddCartItemRequest(1L, 1));

        cartService.remove(memberId, cartService.find(memberId).items().get(0).id());

        assertThat(cartService.find(memberId).items()).isEmpty();
    }
}
