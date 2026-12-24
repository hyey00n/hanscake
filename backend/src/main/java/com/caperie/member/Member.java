package com.caperie.member;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** 회원. DB 의 member 표와 연결된다. */
@Entity
public class Member {

    // 번호는 저장할 때 DB 가 자동으로 붙여 준다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    // 비밀번호 원문이 아니라 알아볼 수 없게 바꾼 값을 저장한다.
    private String passwordHash;
    private String name;

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected Member() {
    }

    // 새 회원을 만들 때 쓴다.
    public Member(String email, String passwordHash, String name) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
    }

    // 아래는 값을 꺼내 보는 메서드(getter).
    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }
}
