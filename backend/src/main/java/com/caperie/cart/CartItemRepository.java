package com.caperie.cart;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** 다른 회원의 항목을 다루지 못하도록 모든 조회에 회원 ID를 함께 받는다. */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = "productOption.product.brand")
    List<CartItem> findByMemberIdOrderById(Long memberId);

    Optional<CartItem> findByIdAndMemberId(Long id, Long memberId);

    Optional<CartItem> findByMemberIdAndProductOptionId(Long memberId, Long productOptionId);
}
