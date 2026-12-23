package com.caperie.order;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.caperie.cart.AddCartItemRequest;
import com.caperie.cart.CartService;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.member.Member;
import com.caperie.member.MemberRepository;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class OrderServiceTest {

    private static final long OPTION_ID = 1L;
    private static final Delivery DELIVERY = new Delivery("받는이", "010-0000-0000", "서울시", null, null);

    @Autowired
    OrderService orderService;

    @Autowired
    OrderExpirer orderExpirer;

    @Autowired
    CartService cartService;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    Long memberId;

    @BeforeEach
    void setUp() {
        memberId = newMember("order@example.com");
    }

    @AfterEach
    void cleanUp() {
        for (String table : new String[]{"order_item", "orders", "cart_item", "member"}) {
            jdbcTemplate.update("DELETE FROM " + table);
        }
        jdbcTemplate.update("UPDATE product_option SET stock = 20");
    }

    @Test
    void 주문하면_재고가_줄고_장바구니가_비워진다() {
        orderService.create(memberId, "key", cartOrder(memberId, 2));

        assertThat(stock()).isEqualTo(18);
        assertThat(cartService.find(memberId).items()).isEmpty();
        assertThat(jdbcTemplate.queryForObject("SELECT total_amount FROM orders", Integer.class)).isEqualTo(128_000);
    }

    @Test
    void 재고가_부족하면_주문과_장바구니를_모두_되돌린다() {
        CreateOrderRequest request = cartOrder(memberId, 21);

        assertThatThrownBy(() -> orderService.create(memberId, "key", request))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.OUT_OF_STOCK));
        assertThat(orderCount()).isZero();
        assertThat(stock()).isEqualTo(20);
        assertThat(cartService.find(memberId).items()).hasSize(1);
    }

    @Test
    void 열_명이_같은_상품을_동시에_주문해도_모두_성공한다() throws Exception {
        List<Callable<String>> orders = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Long buyerId = newMember("buyer" + i + "@example.com");
            CreateOrderRequest request = cartOrder(buyerId, 1);
            orders.add(() -> orderService.create(buyerId, "key", request));
        }

        assertThat(runTogether(orders)).containsOnly("OK");
        assertThat(stock()).isEqualTo(10);
    }

    @Test
    void 같은_주문을_동시에_여러_번_보내도_한_건만_만들어진다() throws Exception {
        CreateOrderRequest request = cartOrder(memberId, 1);

        List<String> results = runTogether(Collections.nCopies(5, () -> orderService.create(memberId, "key", request)));

        assertThat(orderCount()).isEqualTo(1);
        assertThat(stock()).isEqualTo(19);
        assertThat(results).containsOnly("OK");
    }

    @Test
    void 키가_달라도_같은_장바구니_항목은_한_번만_주문된다() throws Exception {
        CreateOrderRequest request = cartOrder(memberId, 1);

        runTogether(List.of(() -> orderService.create(memberId, "first", request),
                () -> orderService.create(memberId, "second", request)));

        assertThat(orderCount()).isEqualTo(1);
        assertThat(stock()).isEqualTo(19);
    }

    @Test
    void 상품_가격이_바뀌어도_주문한_가격은_그대로다() {
        String orderNumber = orderService.create(memberId, "key", cartOrder(memberId, 1));
        jdbcTemplate.update("UPDATE product_option SET price = 1 WHERE id = ?", OPTION_ID);
        try {
            assertThat(orderService.find(memberId, orderNumber).items().get(0).unitPrice()).isEqualTo(64_000);
        } finally {
            jdbcTemplate.update("UPDATE product_option SET price = 64000 WHERE id = ?", OPTION_ID);
        }
    }

    @Test
    void 다른_회원의_주문은_주문번호를_알아도_볼_수_없다() {
        String orderNumber = orderService.create(memberId, "key", cartOrder(memberId, 1));

        assertThatThrownBy(() -> orderService.find(memberId + 1, orderNumber))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void 내_주문을_최신순으로_10개씩_조회한다() {
        for (int i = 0; i < 11; i++) {
            orderService.create(memberId, "key" + i, cartOrder(memberId, 1));
        }
        String latest = orderService.create(memberId, "latest", cartOrder(memberId, 1));

        OrderPageResponse first = orderService.findAll(memberId, 0);

        assertThat(first.orders()).hasSize(10).first().extracting(OrderResponse::orderNumber).isEqualTo(latest);
        assertThat(first.hasNext()).isTrue();
        assertThat(orderService.findAll(memberId, 1).orders()).hasSize(2);
    }

    @Test
    void 취소를_동시에_여러_번_눌러도_재고는_한_번만_복구된다() throws Exception {
        String orderNumber = orderService.create(memberId, "key", cartOrder(memberId, 3));

        List<String> results = runTogether(Collections.nCopies(5, () -> {
            orderService.cancel(memberId, orderNumber);
            return null;
        }));

        assertThat(stock()).isEqualTo(20);
        assertThat(results).containsOnlyOnce("OK");
    }

    @Test
    void 삼십_분이_지난_미결제_주문만_취소하고_재고를_되돌린다() {
        String old = orderService.create(memberId, "old", cartOrder(memberId, 1));
        String paying = orderService.create(memberId, "paying", cartOrder(memberId, 1));
        jdbcTemplate.update("UPDATE orders SET created_at = created_at - INTERVAL 31 MINUTE");
        jdbcTemplate.update("UPDATE orders SET status = 'PAYING' WHERE order_number = ?", paying);
        String recent = orderService.create(memberId, "recent", cartOrder(memberId, 1));

        orderExpirer.expire();

        assertThat(orderService.find(memberId, old).status()).isEqualTo(OrderStatus.CANCELED);
        assertThat(orderService.find(memberId, paying).status()).isEqualTo(OrderStatus.PAYING);
        assertThat(orderService.find(memberId, recent).status()).isEqualTo(OrderStatus.PENDING);
        assertThat(stock()).isEqualTo(18);
    }

    private List<String> runTogether(List<Callable<String>> tasks) throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(tasks.size());
        try (ExecutorService executor = Executors.newFixedThreadPool(tasks.size())) {
            return executor.invokeAll(tasks.stream().map(task -> (Callable<String>) () -> {
                barrier.await();
                try {
                    task.call();
                    return "OK";
                } catch (RuntimeException e) {
                    return e.getClass().getSimpleName();
                }
            }).toList()).stream().map(Future::resultNow).toList();
        }
    }

    private Long newMember(String email) {
        return memberRepository.save(new Member(email, "hash", "회원")).getId();
    }

    /** 장바구니에 담고, 담은 것을 모두 주문하는 요청을 만든다. */
    private CreateOrderRequest cartOrder(Long buyerId, int quantity) {
        cartService.add(buyerId, new AddCartItemRequest(OPTION_ID, quantity));
        return new CreateOrderRequest(Set.of(cartService.find(buyerId).items().get(0).id()), DELIVERY);
    }

    private int stock() {
        return jdbcTemplate.queryForObject("SELECT stock FROM product_option WHERE id = ?", Integer.class, OPTION_ID);
    }

    private int orderCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
    }
}
