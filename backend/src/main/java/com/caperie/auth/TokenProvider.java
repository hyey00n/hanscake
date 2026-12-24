package com.caperie.auth;

import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** 로그인한 사람에게 줄 토큰을 만든다. 토큰 내용은 누구나 읽을 수 있어서 회원 번호만 담는다. */
@Component
public class TokenProvider {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;

    public TokenProvider(JwtEncoder jwtEncoder, JwtProperties properties) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
    }

    public String create(Long memberId) {
        Instant now = Instant.now();
        // 토큰에 담을 내용: 회원 번호, 만든 시각, 끝나는 시각.
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(memberId.toString())
                .issuedAt(now)
                .expiresAt(now.plus(properties.validity()))
                .build();
        // 비밀 열쇠로 서명한다. 누가 내용을 고치면 서명이 맞지 않아서 들킨다.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
