package com.caperie.product;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 브랜드 표를 다루는 곳. */
public interface BrandRepository extends JpaRepository<Brand, Long> {

    // 번호 순서대로 모두 가져온다.
    List<Brand> findAllByOrderById();
}
