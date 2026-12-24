package com.caperie.auth;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** application.yml 의 jwt 설정을 담는다. secret 은 토큰에 서명할 비밀 문자열, validity 는 유효 시간이다. */
@ConfigurationProperties("jwt")
public record JwtProperties(String secret, Duration validity) {

    public JwtProperties {
        // 비밀 문자열이 짧으면 쉽게 뚫리므로 32바이트보다 짧으면 서버가 켜지지 않게 한다.
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT_SECRET은 32바이트 이상이어야 합니다.");
        }
    }

    // 비밀 문자열을 서명에 쓸 수 있는 열쇠로 바꾼다.
    SecretKey key() {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
