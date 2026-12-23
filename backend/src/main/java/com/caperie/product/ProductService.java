package com.caperie.product;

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

    public List<ProductSummaryResponse> findAll() {
        return productRepository.findAllByOrderById().stream().map(ProductSummaryResponse::from).toList();
    }
}
