package com.caperie.auth;

import jakarta.validation.constraints.NotBlank;

/** 로그인할 때 받는 값. @NotBlank 는 비어 있으면 안 된다는 뜻이다. */
public record LoginRequest(@NotBlank String email, @NotBlank String password) {
}
