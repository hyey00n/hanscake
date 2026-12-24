package com.caperie.product;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 상품 조회를 맡는다. readOnly 는 읽기만 한다는 뜻이다. */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // 조건에 맞는 상품 목록.
    public List<ProductSummaryResponse> search(String category, Long brandId, String badge) {
        return productRepository.search(category, brandId, badge).stream().map(ProductSummaryResponse::from).toList();
    }

    // 상품 하나. 없으면 "상품을 찾을 수 없습니다" 오류를 낸다.
    public ProductDetailResponse findById(Long id) {
        return productRepository.findById(id)
                .map(ProductDetailResponse::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }
}
