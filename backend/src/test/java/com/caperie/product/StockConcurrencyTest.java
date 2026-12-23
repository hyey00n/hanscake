package com.caperie.product;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** 다른 스레드에서도 데이터가 보여야 하므로 테스트에 @Transactional을 붙이지 않고 직접 되돌린다. */
@SpringBootTest
class StockConcurrencyTest {

    private static final long OPTION_ID = 1L;

    @Autowired
    StockService stockService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @AfterEach
    void restoreStock() {
        jdbcTemplate.update("UPDATE product_option SET stock = 20 WHERE id = ?", OPTION_ID);
    }

    @Test
    void 재고가_1개일_때_100명이_동시에_사면_1명만_성공한다() throws Exception {
        jdbcTemplate.update("UPDATE product_option SET stock = 1 WHERE id = ?", OPTION_ID);
        AtomicInteger success = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(100)) {
            for (int i = 0; i < 100; i++) {
                executor.submit(() -> {
                    start.await();
                    stockService.decrease(OPTION_ID, 1);
                    return success.incrementAndGet();
                });
            }
            start.countDown();
            executor.shutdown();
            assertThat(executor.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
        }

        Integer stock = jdbcTemplate.queryForObject("SELECT stock FROM product_option WHERE id = ?", Integer.class, OPTION_ID);
        assertThat(success.get()).isEqualTo(1);
        assertThat(stock).isZero();
    }
}
