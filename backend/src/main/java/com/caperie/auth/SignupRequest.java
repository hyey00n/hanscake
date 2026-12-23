package com.caperie.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** BCrypt는 72바이트까지만 처리하므로 비밀번호 길이를 제한한다. */
public record SignupRequest(@NotBlank @Email @Size(max = 100) String email,
                            @NotBlank @Size(min = 8, max = 20) String password,
                            @NotBlank @Size(max = 30) String name) {
}
