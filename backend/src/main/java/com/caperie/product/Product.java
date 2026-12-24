package com.caperie.product;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.BatchSize;

/** 케이크 상품. 사이즈별 가격과 재고는 ProductOption 에 따로 있다. */
@Entity
public class Product {

    // 번호는 저장할 때 DB 가 자동으로 붙여 준다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 여러 상품이 브랜드 하나에 속한다. LAZY 는 실제로 쓸 때 DB 에서 가져오라는 뜻이다.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Brand brand;

    // 상품 하나에 사이즈 옵션이 여러 개 있다.
    // 상품마다 따로 조회하면 느리므로, 상품 100개의 옵션까지 한 번에 모아서 가져온다.
    @BatchSize(size = 100)
    @OneToMany(mappedBy = "product")
    private List<ProductOption> options = new ArrayList<>();

    private String name;
    private String subtitle;
    private String description;
    private String category;
    private String badge;
    // 정가와, 기준이 되는 2호의 판매 가격.
    private int originalPrice;
    private int basePrice;
    private String imageName;
    private String color;
    private String storageInfo;
    private String deliveryInfo;

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected Product() {
    }

    /** 모든 사이즈의 재고가 없으면 품절이다. */
    public boolean isSoldOut() {
        return options.stream().allMatch(option -> option.getStock() == 0);
    }

    // 아래는 값을 꺼내 보는 메서드(getter).
    public Long getId() {
        return id;
    }

    public Brand getBrand() {
        return brand;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getBadge() {
        return badge;
    }

    public int getOriginalPrice() {
        return originalPrice;
    }

    public int getBasePrice() {
        return basePrice;
    }

    public String getImageName() {
        return imageName;
    }

    public String getColor() {
        return color;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getDescription() {
        return description;
    }

    public String getStorageInfo() {
        return storageInfo;
    }

    public String getDeliveryInfo() {
        return deliveryInfo;
    }

    public List<ProductOption> getOptions() {
        return options;
    }
}
