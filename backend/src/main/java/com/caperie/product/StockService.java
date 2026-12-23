package com.caperie.product;

import java.util.Comparator;
import java.util.List;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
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
        if (productOptionRepository.decreaseStock(optionId, quantity) == 0) {
            throw new BusinessException(ErrorCode.OUT_OF_STOCK);
        }
    }

    /** 여러 옵션을 한 트랜잭션에서 차감한다. 하나라도 부족하면 모두 되돌린다. 잠그는 순서를 옵션 ID로 통일한다. */
    @Transactional
    public void decreaseAll(List<StockItem> items) {
        items.stream()
                .sorted(Comparator.comparing(StockItem::optionId))
                .forEach(item -> decrease(item.optionId(), item.quantity()));
    }

    /** 차감할 때와 같은 순서로 잠가 데드락을 피한다. */
    @Transactional
    public void increaseAll(List<StockItem> items) {
        items.stream()
                .sorted(Comparator.comparing(StockItem::optionId))
                .forEach(item -> productOptionRepository.increaseStock(item.optionId(), item.quantity()));
    }
}
