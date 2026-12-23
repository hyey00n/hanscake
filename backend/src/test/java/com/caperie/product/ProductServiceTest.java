package com.caperie.product;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ProductServiceTest {

    @Autowired
    ProductService productService;

    @Test
    void 상품_목록을_브랜드_이름과_함께_조회한다() {
        List<ProductSummaryResponse> products = productService.findAll();

        assertThat(products).hasSize(21);
        assertThat(products.get(0).brand()).isEqualTo("투썸플레이스");
        assertThat(products.get(0).price()).isEqualTo(72000);
        assertThat(products.get(0).soldOut()).isFalse();
    }
}
