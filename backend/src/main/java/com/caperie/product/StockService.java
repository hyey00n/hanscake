package com.caperie.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final ProductOptionRepository productOptionRepository;

    public StockService(ProductOptionRepository productOptionRepository) {
        this.productOptionRepository = productOptionRepository;
    }

    @Transactional
    public void decrease(Long optionId, int quantity) {
        productOptionRepository.findById(optionId).orElseThrow().decreaseStock(quantity);
    }
}
