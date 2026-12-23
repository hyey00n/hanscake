package com.caperie.order;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByMemberIdAndIdempotencyKey(Long memberId, String idempotencyKey);

    Optional<Order> findByOrderNumberAndMemberId(String orderNumber, Long memberId);

    /** 같은 시각의 주문도 순서가 흔들리지 않도록 id로 정렬한다. */
    Slice<Order> findByMemberIdOrderByIdDesc(Long memberId, Pageable pageable);

    /** 지금 상태가 from일 때만 바꾼다. 동시에 요청해도 한 번만 1을 돌려준다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Order o set o.status = :to where o.id = :id and o.status = :from")
    int changeStatus(Long id, OrderStatus from, OrderStatus to);

    List<Order> findTop100ByStatusAndCreatedAtBeforeOrderById(OrderStatus status, Instant createdAt);
}
