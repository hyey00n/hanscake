package com.caperie.order;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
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

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderNumber;
    private Long memberId;
    private String idempotencyKey;

    // 순서 번호로 저장하면 값을 추가할 때 기존 데이터의 뜻이 바뀌므로 이름으로 저장한다.
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Embedded
    private Delivery delivery;

    private int itemsAmount;
    private int deliveryFee;
    private int totalAmount;
    private Instant createdAt;

    @BatchSize(size = 100)
    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    public Order(Long memberId, String idempotencyKey, Delivery delivery, OrderPrice price) {
        // 주문번호로 주문량을 짐작할 수 없도록 무작위 값을 쓴다.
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

    public void addItem(ProductOption option, int quantity) {
        items.add(new OrderItem(this, option, quantity));
    }

    public void cancel() {
        if (status != OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.CANNOT_CANCEL);
        }
        status = OrderStatus.CANCELED;
    }

    public Long getId() {
        return id;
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
