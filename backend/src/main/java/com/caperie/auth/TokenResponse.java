package com.caperie.auth;

/** 로그인에 성공했을 때 돌려주는 값. */
public record TokenResponse(String accessToken) {
}
