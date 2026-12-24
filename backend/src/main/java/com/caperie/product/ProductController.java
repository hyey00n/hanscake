package com.caperie.product;

import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 상품 요청을 받는 곳. 로그인하지 않아도 볼 수 있다. */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 상품 목록. 종류, 브랜드, 배지로 고를 수 있고, 보내지 않은 조건은 무시한다.
    @GetMapping
    public List<ProductSummaryResponse> search(@RequestParam(required = false) String category,
                                               @RequestParam(required = false) Long brandId,
                                               @RequestParam(required = false) String badge) {
        return productService.search(category, brandId, badge);
    }

    // 상품 하나 자세히 보기.
    @GetMapping("/{id}")
    public ProductDetailResponse findById(@PathVariable Long id) {
        return productService.findById(id);
    }
}
