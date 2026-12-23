package com.caperie.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {

    /** 재고 확인과 차감을 한 문장으로 처리한다. 재고가 부족하면 0을 돌려준다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ProductOption o set o.stock = o.stock - :quantity where o.id = :id and o.stock >= :quantity")
    int decreaseStock(Long id, int quantity);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ProductOption o set o.stock = o.stock + :quantity where o.id = :id")
    void increaseStock(Long id, int quantity);
}
