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

        productService.search(null, null, null);

        // 목록과 브랜드 1번 + 옵션 IN 쿼리 1번 (수정 전 29번)
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }
}
