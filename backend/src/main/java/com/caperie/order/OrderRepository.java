package com.caperie.order;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByMemberIdAndIdempotencyKey(Long memberId, String idempotencyKey);

    Optional<Order> findByOrderNumberAndMemberId(String orderNumber, Long memberId);

    /** 같은 시각의 주문도 순서가 흔들리지 않도록 id로 정렬한다. */
    Slice<Order> findByMemberIdOrderByIdDesc(Long memberId, Pageable pageable);
}
