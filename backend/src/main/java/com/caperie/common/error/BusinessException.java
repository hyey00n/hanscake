package com.caperie.common.error;

/** "재고 부족"처럼 우리가 정한 규칙을 어겼을 때 던지는 오류. 이 오류가 나면 그동안 바꾼 DB 값도 되돌아간다. */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
