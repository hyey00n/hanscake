package com.caperie.product;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class ProductQueryCountTest {

    @Autowired
    ProductService productService;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Test
    void 상품_목록을_조회할_때_실행되는_쿼리_수() {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        productService.findAll();

        // 목록 1번 + 브랜드 7번 + 상품별 옵션 21번
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(29);
    }
}
