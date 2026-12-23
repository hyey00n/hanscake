package com.caperie.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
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
        List<ProductSummaryResponse> products = productService.search(null, null, null);

        assertThat(products).hasSize(21);
        assertThat(products.get(0).brand()).isEqualTo("투썸플레이스");
        assertThat(products.get(0).price()).isEqualTo(72000);
        assertThat(products.get(0).soldOut()).isFalse();
    }

    @Test
    void 상품_상세를_사이즈별_가격과_함께_조회한다() {
        ProductDetailResponse product = productService.findById(1L);

        assertThat(product.options()).extracting(ProductDetailResponse.Option::price)
                .containsExactlyInAnyOrder(64000, 72000, 84000);
    }

    @Test
    void 없는_상품은_찾을_수_없다고_응답한다() {
        assertThatThrownBy(() -> productService.findById(9999L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @Test
    void 카테고리와_브랜드_조건을_함께_적용한다() {
        assertThat(productService.search("타르트", null, null)).hasSize(8);
        assertThat(productService.search(null, null, "new")).hasSize(5);
        assertThat(productService.search("타르트", null, "new")).hasSize(3);
    }
}
