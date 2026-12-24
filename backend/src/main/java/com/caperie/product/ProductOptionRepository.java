package com.caperie.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/** 사이즈 옵션 표를 다루는 곳. 재고도 여기서 바꾼다. */
public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {

    /** 재고 빼기. 확인과 빼기를 한 문장으로 해서, 동시에 주문해도 재고보다 많이 팔리지 않는다. 부족하면 0 을 돌려준다. */
    // 재고 되돌리기.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ProductOption o set o.stock = o.stock - :quantity where o.id = :id and o.stock >= :quantity")
    int decreaseStock(Long id, int quantity);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ProductOption o set o.stock = o.stock + :quantity where o.id = :id")
    void increaseStock(Long id, int quantity);
}
