package com.caperie.order;

import com.caperie.product.ProductOption;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** 주문에 들어 있는 상품 한 줄. 주문한 때의 이름과 가격을 복사해 두어, 나중에 상품이 바뀌어도 주문 내역은 그대로다. */
@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 어느 주문에 들어 있는지.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Order order;

    private Long productOptionId;
    private String productName;
    private String optionSize;
    private int unitPrice;
    private int quantity;

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected OrderItem() {
    }

    // 지금의 상품 정보를 복사해서 담는다.
    OrderItem(Order order, ProductOption option, int quantity) {
        this.order = order;
        this.productOptionId = option.getId();
        this.productName = option.getProduct().getName();
        this.optionSize = option.getSize();
        this.unitPrice = option.getPrice();
        this.quantity = quantity;
    }

    // 아래는 값을 꺼내 보는 메서드(getter).
    public Long getProductOptionId() {
        return productOptionId;
    }

    public String getProductName() {
        return productName;
    }

    public String getOptionSize() {
        return optionSize;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}
