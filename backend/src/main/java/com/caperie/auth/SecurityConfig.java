package com.caperie.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** 로그인이 필요한 주소와 필요 없는 주소를 정하는 보안 설정. */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    // @Bean: 여기서 만든 객체를 스프링이 보관했다가 필요한 곳에 넣어 준다.
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UnauthorizedEntryPoint entryPoint) throws Exception {
        return http
                // CORS: 다른 주소(화면)에서 온 요청을 허락하는 규칙.
                // 로그인 검사보다 먼저 적용해야, 브라우저가 미리 보내는 확인용(OPTIONS) 요청이 막히지 않는다.
                .cors(Customizer.withDefaults())
                // CSRF 는 쿠키로 로그인할 때 필요한 방어다. 여기서는 쿠키 대신 토큰을 쓰므로 끈다.
                .csrf(csrf -> csrf.disable())
                // 서버가 로그인 상태를 기억하지 않는다. 요청마다 토큰으로 확인한다.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 상품과 브랜드 조회, 회원가입, 로그인은 누구나 할 수 있다.
                        .requestMatchers(HttpMethod.GET, "/api/v1/products/**", "/api/v1/brands").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/**").permitAll()
                        // 나머지는 모두 로그인해야 한다.
                        .anyRequest().authenticated())
                // 요청에 담긴 토큰을 검사한다. 토큰이 잘못되면 entryPoint 가 401 로 답한다.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(entryPoint))
                .exceptionHandling(exception -> exception.authenticationEntryPoint(entryPoint))
                .build();
    }

    // 비밀번호를 알아볼 수 없게 바꾸는 도구.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 토큰을 만드는 도구.
    @Bean
    JwtEncoder jwtEncoder(JwtProperties properties) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(properties.key()));
    }

    // 토큰이 진짜인지, 유효 시간이 남았는지 검사하는 도구.
    @Bean
    JwtDecoder jwtDecoder(JwtProperties properties) {
        return NimbusJwtDecoder.withSecretKey(properties.key()).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
