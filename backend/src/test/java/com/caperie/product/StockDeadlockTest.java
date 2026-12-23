package com.caperie.product;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class StockDeadlockTest {

    private static final int ROUNDS = 200;

    @Autowired
    StockService stockService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void fillStock() {
        jdbcTemplate.update("UPDATE product_option SET stock = 1000 WHERE id IN (4, 5)");
    }

    @AfterEach
    void restoreStock() {
        jdbcTemplate.update("UPDATE product_option SET stock = 20 WHERE id IN (4, 5)");
    }

    @Test
    void 두_주문이_같은_상품을_반대_순서로_담아도_모두_성공한다() throws Exception {
        List<StockItem> forward = List.of(new StockItem(4L, 1), new StockItem(5L, 1));
        AtomicInteger deadlocks = new AtomicInteger();
        CyclicBarrier barrier = new CyclicBarrier(2);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            for (List<StockItem> items : List.of(forward, forward.reversed())) {
                executor.submit(() -> {
                    for (int i = 0; i < ROUNDS; i++) {
                        barrier.await(10, TimeUnit.SECONDS);
                        try {
                            stockService.decreaseAll(items);
                        } catch (PessimisticLockingFailureException e) {
                            deadlocks.incrementAndGet();
                        }
                    }
                    return null;
                });
            }
            executor.shutdown();
            assertThat(executor.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
        }

        Integer stock = jdbcTemplate.queryForObject("SELECT stock FROM product_option WHERE id = 4", Integer.class);
        assertThat(deadlocks.get()).isZero();
        assertThat(stock).isEqualTo(1000 - ROUNDS * 2);
    }
}
