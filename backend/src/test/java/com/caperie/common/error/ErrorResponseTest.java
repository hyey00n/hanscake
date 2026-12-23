package com.caperie.common.error;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ErrorResponseTest {

    @Test
    void 에러_코드의_이름과_메시지를_담는다() {
        ErrorResponse response = ErrorResponse.from(ErrorCode.INVALID_INPUT);

        assertThat(response.code()).isEqualTo("INVALID_INPUT");
        assertThat(response.message()).isEqualTo("입력값을 확인해주세요.");
    }
}
