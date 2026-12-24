package com.caperie.common.error;

/** 에러가 났을 때 돌려주는 모양. 예: { "code": "OUT_OF_STOCK", "message": "재고가 부족합니다." } */
public record ErrorResponse(String code, String message) {

    public static ErrorResponse from(ErrorCode errorCode) {
        return new ErrorResponse(errorCode.name(), errorCode.message());
    }
}
