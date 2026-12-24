package com.caperie.order;

import com.caperie.product.ProductOption;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

/** 주문 한 건. order 는 DB 에서 이미 쓰는 단어라 표 이름을 orders 로 지었다. */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 고객에게 보여 주는 주문번호.
    private String orderNumber;
    private Long memberId;
    // 화면이 주문마다 하나씩 만들어 보내는 값. 같은 값이 또 오면 같은 주문으로 본다.
    private String idempotencyKey;

    // 상태를 0, 1, 2 같은 번호로 저장하면 나중에 상태를 추가할 때 뜻이 뒤바뀔 수 있어서 이름으로 저장한다.
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Embedded
    private Delivery delivery;

    // 상품 금액, 배송비, 총 금액. 나중에 가격이 바뀌어도 주문한 때의 금액이 남는다.
    private int itemsAmount;
    private int deliveryFee;
    private int totalAmount;
    private Instant createdAt;

    // 주문 하나에 상품이 여러 개 들어간다. 주문을 저장하면 상품들도 함께 저장된다(PERSIST).
    @BatchSize(size = 100)
    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    private List<OrderItem> items = new ArrayList<>();

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected Order() {
    }

    // 새 주문을 만든다. 처음 상태는 결제를 기다리는 PENDING 이다.
    public Order(Long memberId, String idempotencyKey, Delivery delivery, OrderPrice price) {
        // 1, 2, 3 처럼 차례대로 지으면 하루에 몇 건 팔렸는지 들키므로 무작위 값을 쓴다.
        this.orderNumber = UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        this.memberId = memberId;
        this.idempotencyKey = idempotencyKey;
        this.status = OrderStatus.PENDING;
        this.delivery = delivery;
        this.itemsAmount = price.itemsAmount();
        this.deliveryFee = price.deliveryFee();
        this.totalAmount = price.totalAmount();
        this.createdAt = Instant.now();
    }

    // 주문에 상품을 추가한다.
    public void addItem(ProductOption option, int quantity) {
        items.add(new OrderItem(this, option, quantity));
    }

    // 아래는 값을 꺼내 보는 메서드(getter).
    public Long getId() {
        return id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public int getItemsAmount() {
        return itemsAmount;
    }

    public int getDeliveryFee() {
        return deliveryFee;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}
