package com.caperie.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 우리 화면의 주소에서 오는 요청만 허락한다. 주소에는 /hanscake 같은 경로를 적지 않는다. */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    // 설정(cors.allowed-origins)이 없으면 콜론 뒤의 주소를 기본값으로 쓴다.
    public CorsConfig(@Value("${cors.allowed-origins:http://localhost:3000,https://hyey00n.github.io}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // /api 로 시작하는 주소에, 적어 둔 주소와 방법으로 온 요청만 받는다.
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PATCH", "DELETE");
    }
}
