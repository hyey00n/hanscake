package com.caperie.member;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** 회원 표를 다루는 곳. 메서드 이름만 지으면 스프링이 조회문을 만들어 준다. */
public interface MemberRepository extends JpaRepository<Member, Long> {

    // 이메일로 회원을 찾는다. 없을 수도 있어서 Optional 로 받는다.
    Optional<Member> findByEmail(String email);

    // 그 이메일로 가입한 회원이 있는지 확인한다.
    boolean existsByEmail(String email);
}
