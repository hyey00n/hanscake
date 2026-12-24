package com.caperie.cart;

import java.util.Collection;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** 장바구니 표를 다루는 곳. 남의 장바구니를 건드리지 못하도록 항상 회원 번호를 함께 받는다. */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // 메서드 이름만 지으면 스프링이 조회문을 만들어 준다. @EntityGraph 는 옵션, 상품, 브랜드까지 한 번에 가져온다.
    @EntityGraph(attributePaths = "productOption.product.brand")
    List<CartItem> findByMemberIdOrderById(Long memberId);

    // Optional: 값이 있을 수도, 없을 수도 있다는 뜻이다.
    Optional<CartItem> findByIdAndMemberId(Long id, Long memberId);

    /** 없으면 추가하고, 있으면 수량을 더한다. 한 문장이라 빠르게 두 번 눌러도 수량이 정확하다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            INSERT INTO cart_item (member_id, product_option_id, quantity)
            VALUES (:memberId, :optionId, :quantity)
            ON DUPLICATE KEY UPDATE quantity = quantity + :quantity
            """)
    void addQuantity(Long memberId, Long optionId, int quantity);

    // 주문할 때 고른 항목들을 가져온다.
    @EntityGraph(attributePaths = "productOption.product")
    List<CartItem> findByMemberIdAndIdIn(Long memberId, Collection<Long> ids);

    /** 내 항목만 지우고, 실제로 지운 개수를 돌려준다. */
    @Modifying(flushAutomatically = true)
    @Query("delete from CartItem c where c.memberId = :memberId and c.id in :ids")
    int deleteMine(Long memberId, Collection<Long> ids);
}
