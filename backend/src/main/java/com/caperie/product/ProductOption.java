package com.caperie.product;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class ProductOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Product product;

    private String size;
    private String serves;
    private int price;
    private int stock;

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
