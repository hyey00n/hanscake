package com.caperie.cart;

import com.caperie.product.ProductOption;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long memberId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ProductOption productOption;

    private int quantity;

    protected CartItem() {
    }

    public CartItem(Long memberId, ProductOption productOption, int quantity) {
        this.memberId = memberId;
        this.productOption = productOption;
        this.quantity = quantity;
    }

    public void addQuantity(int amount) {
        quantity += amount;
    }

    public void changeQuantity(int newQuantity) {
        quantity = newQuantity;
    }

    public int amount() {
        return productOption.getPrice() * quantity;
    }

    public Long getId() {
        return id;
    }

    public ProductOption getProductOption() {
        return productOption;
    }

    public int getQuantity() {
        return quantity;
    }
}
