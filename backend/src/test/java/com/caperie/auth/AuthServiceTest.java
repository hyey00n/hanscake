package com.caperie.auth;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.CyclicBarrier;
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

    @Autowired
    JwtDecoder jwtDecoder;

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

    @Test
    void 같은_이메일로_동시에_가입하면_한_명만_성공하고_나머지는_중복으로_응답한다() throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(5);
        Callable<String> signup = () -> {
            barrier.await();
            try {
                authService.signup(REQUEST);
                return "OK";
            } catch (BusinessException e) {
                return e.errorCode().name();
            } catch (RuntimeException e) {
                return e.getClass().getSimpleName();
            }
        };
        try (ExecutorService executor = Executors.newFixedThreadPool(5)) {
            List<String> results = executor.invokeAll(List.of(signup, signup, signup, signup, signup)).stream()
                    .map(Future::resultNow).sorted().toList();

            assertThat(results).containsExactly("DUPLICATE_EMAIL", "DUPLICATE_EMAIL", "DUPLICATE_EMAIL",
                    "DUPLICATE_EMAIL", "OK");
        }
    }

    @Test
    void 로그인하면_회원_ID가_담긴_토큰을_받는다() {
        Long memberId = authService.signup(REQUEST);

        TokenResponse token = authService.login(new LoginRequest(REQUEST.email(), REQUEST.password()));

        assertThat(jwtDecoder.decode(token.accessToken()).getSubject()).isEqualTo(memberId.toString());
    }

    @Test
    void 비밀번호가_틀려도_이메일이_없어도_같은_에러로_응답한다() {
        authService.signup(REQUEST);

        for (LoginRequest wrong : List.of(new LoginRequest(REQUEST.email(), "wrong-password"),
                new LoginRequest("none@example.com", REQUEST.password()))) {
            assertThatThrownBy(() -> authService.login(wrong))
                    .isInstanceOfSatisfying(BusinessException.class,
                            e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.LOGIN_FAILED));
        }
    }
}
