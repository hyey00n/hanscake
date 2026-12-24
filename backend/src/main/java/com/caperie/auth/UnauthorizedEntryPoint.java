package com.caperie.auth;

import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/** 로그인하지 않은 요청에 401 로 답한다. 다른 에러와 모양이 같도록 GlobalExceptionHandler 에 넘긴다. */
@Component
public class UnauthorizedEntryPoint implements AuthenticationEntryPoint {

    private final HandlerExceptionResolver resolver;

    public UnauthorizedEntryPoint(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e) {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        resolver.resolveException(request, response, null, new BusinessException(ErrorCode.UNAUTHORIZED));
    }
}
