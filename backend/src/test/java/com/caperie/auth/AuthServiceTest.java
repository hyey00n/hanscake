package com.caperie.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.member.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AuthServiceTest {

    private static final SignupRequest REQUEST = new SignupRequest("test@example.com", "password1", "테스트");

    @Autowired
    AuthService authService;

    @Autowired
    MemberRepository memberRepository;

    @AfterEach
    void cleanUp() {
        memberRepository.deleteAll();
    }

    @Test
    void 비밀번호를_해시로_저장한다() {
        authService.signup(REQUEST);

        String saved = memberRepository.findByEmail(REQUEST.email()).orElseThrow().getPasswordHash();
        assertThat(saved).startsWith("$2").doesNotContain(REQUEST.password());
    }

    @Test
    void 같은_이메일로_두_번_가입할_수_없다() {
        authService.signup(REQUEST);

        assertThatThrownBy(() -> authService.signup(REQUEST))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.DUPLICATE_EMAIL));
    }
}
