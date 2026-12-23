package com.caperie.product;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductSummaryResponse> search(String category, Long brandId, String badge) {
        return productRepository.search(category, brandId, badge).stream().map(ProductSummaryResponse::from).toList();
    }

    public ProductDetailResponse findById(Long id) {
        return productRepository.findById(id)
                .map(ProductDetailResponse::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }
}
