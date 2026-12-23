package com.caperie.common;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class CorsConfigTest {

    @Autowired
    WebApplicationContext context;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void 배포한_화면의_요청을_허용한다() throws Exception {
        mockMvc.perform(get("/api/v1/brands").header("Origin", "https://hyey00n.github.io"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://hyey00n.github.io"));
    }

    @Test
    void 모르는_주소의_요청은_거절한다() throws Exception {
        mockMvc.perform(get("/api/v1/brands").header("Origin", "https://example.com"))
                .andExpect(status().isForbidden());
    }

    @Test
    void 토큰을_보내기_전의_사전_요청을_허용한다() throws Exception {
        mockMvc.perform(options("/api/v1/members/me")
                        .header("Origin", "https://hyey00n.github.io")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://hyey00n.github.io"));
    }
}
