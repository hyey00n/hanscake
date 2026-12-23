package com.caperie.product;

import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /** 브랜드는 상품마다 하나라서 함께 조인해도 행이 늘어나지 않는다. */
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
