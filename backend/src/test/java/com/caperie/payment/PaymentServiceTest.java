package com.caperie.payment;

import com.caperie.product.ProductService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.member.Member;
import com.caperie.member.MemberRepository;
import com.caperie.order.Delivery;
import com.caperie.order.Order;
import com.caperie.order.OrderPrice;
import com.caperie.order.OrderRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class PaymentServiceTest {

    @Autowired
    PaymentService paymentService;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    ProductService productService;

    @MockitoBean
    PaymentGateway paymentGateway;

    Long memberId;

    @BeforeEach
    void setUp() {
        memberId = memberRepository.save(new Member("pay@example.com", "hash", "회원")).getId();
    }

    @AfterEach
    void cleanUp() {
        for (String table : new String[]{"payment", "order_item", "orders", "member"}) {
            jdbcTemplate.update("DELETE FROM " + table);
        }
    }

    @Test
    void 결제가_승인되면_주문이_결제_완료가_된다() {
        String orderNumber = newOrder("key");

        paymentService.confirm(memberId, new ConfirmPaymentRequest("pay-1", orderNumber, 72_000));

        assertThat(status(orderNumber)).isEqualTo("PAID");
        assertThat(paymentCount()).isEqualTo(1);
    }

    @Test
    void 금액이_다르면_결제사에_승인을_요청하지_않는다() {
        String orderNumber = newOrder("key");

        assertThatThrownBy(() -> paymentService.confirm(memberId, new ConfirmPaymentRequest("pay-1", orderNumber, 100)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.AMOUNT_MISMATCH));
        verify(paymentGateway, never()).approve(any(), any(), anyInt());
        assertThat(status(orderNumber)).isEqualTo("PENDING");
    }

    @Test
    void 결제사가_느려도_상품_조회는_기다리지_않는다() throws Exception {
        int payments = 20;
        CountDownLatch gatewayCalled = new CountDownLatch(10);
        doAnswer(invocation -> {
            gatewayCalled.countDown();
            Thread.sleep(1000);
            return null;
        }).when(paymentGateway).approve(any(), any(), anyInt());
        List<String> orderNumbers = new ArrayList<>();
        for (int i = 0; i < payments; i++) {
            orderNumbers.add(newOrder("key" + i));
        }

        try (ExecutorService executor = Executors.newFixedThreadPool(payments)) {
            List<Future<?>> results = new ArrayList<>();
            for (String orderNumber : orderNumbers) {
                results.add(executor.submit(() -> paymentService.confirm(memberId,
                        new ConfirmPaymentRequest("pay-" + orderNumber, orderNumber, 72_000))));
            }
            assertThat(gatewayCalled.await(5, TimeUnit.SECONDS)).isTrue();

            long start = System.nanoTime();
            productService.search(null, null, null);
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

            for (Future<?> result : results) {
                result.get();
            }
            assertThat(paymentCount()).isEqualTo(payments);
            assertThat(elapsedMillis).isLessThan(500);
        }
    }

    @Test
    void 결제가_거절되면_다시_결제할_수_있다() {
        String orderNumber = newOrder("key");
        doThrow(new BusinessException(ErrorCode.PAYMENT_DECLINED)).when(paymentGateway).approve(any(), any(), anyInt());

        assertThatThrownBy(() -> paymentService.confirm(memberId, new ConfirmPaymentRequest("pay-1", orderNumber, 72_000)))
                .isInstanceOf(BusinessException.class);

        assertThat(status(orderNumber)).isEqualTo("PENDING");
    }

    @Test
    void 결제사_응답을_받지_못하면_결제_중으로_남긴다() {
        String orderNumber = newOrder("key");
        doThrow(new IllegalStateException("timeout")).when(paymentGateway).approve(any(), any(), anyInt());

        assertThatThrownBy(() -> paymentService.confirm(memberId, new ConfirmPaymentRequest("pay-1", orderNumber, 72_000)))
                .isInstanceOf(IllegalStateException.class);

        assertThat(status(orderNumber)).isEqualTo("PAYING");
    }

    private String newOrder(String key) {
        Delivery delivery = new Delivery("받는이", "010-0000-0000", "서울시", null, null);
        return orderRepository.save(new Order(memberId, key, delivery, OrderPrice.of(72_000))).getOrderNumber();
    }

    private String status(String orderNumber) {
        return jdbcTemplate.queryForObject("SELECT status FROM orders WHERE order_number = ?", String.class, orderNumber);
    }

    private int paymentCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM payment", Integer.class);
    }
}
