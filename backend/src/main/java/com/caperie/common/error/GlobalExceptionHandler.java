package com.caperie.common.error;

import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 모든 컨트롤러에서 난 오류를 여기서 모아 처리한다. 그래서 컨트롤러마다 try-catch 를 쓰지 않아도 된다. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 우리가 던진 오류는 그 안의 에러 종류대로 답한다.
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        return toResponse(e.errorCode());
    }

    /** 입력값이 잘못된 경우(빈 값, 틀린 형식, 읽을 수 없는 JSON)는 모두 "입력값을 확인해주세요"로 답한다. */
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            ServletRequestBindingException.class, MethodArgumentTypeMismatchException.class,
            HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleInvalidInput(Exception e) {
        return toResponse(ErrorCode.INVALID_INPUT);
    }

    // 에러 종류를 상태 번호와 내용으로 바꾼다.
    private ResponseEntity<ErrorResponse> toResponse(ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.status()).body(ErrorResponse.from(errorCode));
    }
}
