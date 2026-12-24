package com.caperie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 서버의 시작점. main 을 실행하면 스프링 부트 서버가 켜진다. */
@SpringBootApplication
public class CaperieApplication {

	public static void main(String[] args) {
		SpringApplication.run(CaperieApplication.class, args);
	}

}
