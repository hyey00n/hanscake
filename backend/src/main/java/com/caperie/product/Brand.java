package com.caperie.product;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** 케이크 브랜드. DB 의 brand 표와 연결된다. */
@Entity
public class Brand {

    // 번호는 저장할 때 DB 가 자동으로 붙여 준다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected Brand() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
