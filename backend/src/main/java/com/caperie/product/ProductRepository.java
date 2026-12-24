package com.caperie.product;

import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** 상품 표를 다루는 곳. */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** 조건에 맞는 상품을 찾는다. 값이 null 인 조건은 건너뛴다. 상품을 가져올 때 브랜드도 함께 가져온다. */
    @EntityGraph(attributePaths = "brand")
    @Query("""
            select p from Product p
            where (:category is null or p.category = :category)
              and (:brandId is null or p.brand.id = :brandId)
              and (:badge is null or p.badge = :badge)
            order by p.id
            """)
    List<Product> search(String category, Long brandId, String badge);
}
