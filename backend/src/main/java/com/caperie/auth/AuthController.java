package com.caperie.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 회원가입과 로그인 요청을 받는 곳. 컨트롤러는 요청을 받아 서비스에 일을 맡기고 결과를 돌려준다. */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    // 필요한 객체는 직접 만들지 않고 생성자로 받는다. 스프링이 알아서 넣어 준다.
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 회원가입. @Valid 는 입력값 검사, @RequestBody 는 받은 JSON 을 객체로 바꾸라는 뜻이다.
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public SignupResponse signup(@Valid @RequestBody SignupRequest request) {
        return new SignupResponse(authService.signup(request));
    }

    // 로그인. 성공하면 토큰을 돌려준다.
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    // record: 값을 담아 나르는 간단한 클래스. 여기서는 새 회원 번호를 돌려준다.
    public record SignupResponse(Long memberId) {
    }
}
