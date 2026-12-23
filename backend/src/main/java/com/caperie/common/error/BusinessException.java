package com.caperie.common.error;

/** 업무 규칙을 어겼을 때 던진다. RuntimeException이라 트랜잭션이 롤백된다. */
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
