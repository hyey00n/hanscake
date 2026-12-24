package com.caperie.order;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** 주문 표를 다루는 곳. */
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 같은 키로 이미 만든 주문이 있는지 찾는다.
    Optional<Order> findByMemberIdAndIdempotencyKey(Long memberId, String idempotencyKey);

    // 주문번호로 찾되, 내 주문만 찾는다.
    Optional<Order> findByOrderNumberAndMemberId(String orderNumber, Long memberId);

    /** 내 주문을 최근 것부터 한 페이지씩 가져온다. 나중에 만든 주문일수록 번호(id)가 크다. */
    Slice<Order> findByMemberIdOrderByIdDesc(Long memberId, Pageable pageable);

    /** 지금 상태가 from 일 때만 to 로 바꾼다. 동시에 여러 번 요청해도 한 번만 성공(1)하고, 나머지는 0 을 돌려준다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Order o set o.status = :to where o.id = :id and o.status = :from")
    int changeStatus(Long id, OrderStatus from, OrderStatus to);

    // 정해진 시각보다 먼저 만든 주문을 100건까지 찾는다. (자동 취소에 쓴다)
    List<Order> findTop100ByStatusAndCreatedAtBeforeOrderById(OrderStatus status, Instant createdAt);
}
