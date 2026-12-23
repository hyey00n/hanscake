package com.caperie.cart;

import java.util.Collection;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** 다른 회원의 항목을 다루지 못하도록 모든 조회에 회원 ID를 함께 받는다. */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = "productOption.product.brand")
    List<CartItem> findByMemberIdOrderById(Long memberId);

    Optional<CartItem> findByIdAndMemberId(Long id, Long memberId);

    /** 없으면 추가하고 있으면 수량을 더하는 일을 한 문장으로 처리한다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            INSERT INTO cart_item (member_id, product_option_id, quantity)
            VALUES (:memberId, :optionId, :quantity)
            ON DUPLICATE KEY UPDATE quantity = quantity + :quantity
            """)
    void addQuantity(Long memberId, Long optionId, int quantity);

    @EntityGraph(attributePaths = "productOption.product")
    List<CartItem> findByMemberIdAndIdIn(Long memberId, Collection<Long> ids);

    /** 실제로 지운 개수를 돌려준다. */
    @Modifying(flushAutomatically = true)
    @Query("delete from CartItem c where c.memberId = :memberId and c.id in :ids")
    int deleteMine(Long memberId, Collection<Long> ids);
}
