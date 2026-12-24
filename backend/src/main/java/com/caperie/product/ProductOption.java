package com.caperie.product;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** 상품의 사이즈 옵션(1호, 2호, 3호). 가격과 재고를 사이즈마다 따로 가진다. */
@Entity
public class ProductOption {

    // 번호는 저장할 때 DB 가 자동으로 붙여 준다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 어느 상품의 옵션인지.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Product product;

    private String size;
    // 몇 명이 먹기 좋은지. 예: 4-6인
    private String serves;
    private int price;
    // 남은 재고.
    private int stock;

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected ProductOption() {
    }

    public int getStock() {
        return stock;
    }

    public Long getId() {
        return id;
    }

    public String getSize() {
        return size;
    }

    public String getServes() {
        return serves;
    }

    public int getPrice() {
        return price;
    }

    public Product getProduct() {
        return product;
    }
}
