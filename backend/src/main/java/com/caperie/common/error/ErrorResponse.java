package com.caperie.common.error;

/** 모든 API가 함께 쓰는 에러 응답 형식 */
public record ErrorResponse(String code, String message) {

    public static ErrorResponse from(ErrorCode errorCode) {
        return new ErrorResponse(errorCode.name(), errorCode.message());
    }
}
