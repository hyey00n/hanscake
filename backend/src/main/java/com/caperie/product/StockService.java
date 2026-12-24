package com.caperie.product;

import java.util.Comparator;
import java.util.List;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고를 빼고 되돌리는 일을 맡는다. */
@Service
public class StockService {

    private final ProductOptionRepository productOptionRepository;

    public StockService(ProductOptionRepository productOptionRepository) {
        this.productOptionRepository = productOptionRepository;
    }

    // 옵션 하나의 재고를 뺀다. 바뀐 줄이 없으면(0) 재고가 부족한 것이다.
    @Transactional
    public void decrease(Long optionId, int quantity) {
        if (productOptionRepository.decreaseStock(optionId, quantity) == 0) {
            throw new BusinessException(ErrorCode.OUT_OF_STOCK);
        }
    }

    /** 여러 옵션의 재고를 함께 뺀다. 하나라도 부족하면 모두 되돌린다. */
    @Transactional
    public void decreaseAll(List<StockItem> items) {
        // 항상 옵션 번호 순서로 뺀다. 순서가 제각각이면 두 주문이 서로를 끝없이 기다릴 수 있다(데드락).
        items.stream()
                .sorted(Comparator.comparing(StockItem::optionId))
                .forEach(item -> decrease(item.optionId(), item.quantity()));
    }

    /** 여러 옵션의 재고를 되돌린다. 뺄 때와 같은 순서로 처리해서 데드락을 피한다. */
    @Transactional
    public void increaseAll(List<StockItem> items) {
        items.stream()
                .sorted(Comparator.comparing(StockItem::optionId))
                .forEach(item -> productOptionRepository.increaseStock(item.optionId(), item.quantity()));
    }
}
