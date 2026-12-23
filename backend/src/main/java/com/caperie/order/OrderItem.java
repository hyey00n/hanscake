package com.caperie.order;

import com.caperie.product.ProductOption;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Order order;

    private Long productOptionId;
    private String productName;
    private String optionSize;
    private int unitPrice;
    private int quantity;

    protected OrderItem() {
    }

    OrderItem(Order order, ProductOption option, int quantity) {
        this.order = order;
        this.productOptionId = option.getId();
        this.productName = option.getProduct().getName();
        this.optionSize = option.getSize();
        this.unitPrice = option.getPrice();
        this.quantity = quantity;
    }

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
