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

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Brand brand;

    // 옵션을 조인하면 행이 늘어나므로 IN 쿼리로 모아서 조회한다.
    @BatchSize(size = 100)
    @OneToMany(mappedBy = "product")
    private List<ProductOption> options = new ArrayList<>();

    private String name;
    private String subtitle;
    private String description;
    private String category;
    private String badge;
    private int originalPrice;
    private int basePrice;
    private String imageName;
    private String color;
    private String storageInfo;
    private String deliveryInfo;

    protected Product() {
    }

    /** 모든 사이즈의 재고가 없으면 품절이다. */
    public boolean isSoldOut() {
        return options.stream().allMatch(option -> option.getStock() == 0);
    }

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
