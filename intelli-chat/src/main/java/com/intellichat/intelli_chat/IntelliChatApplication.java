package com.intellichat.intelli_chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class IntelliChatApplication {

	public static void main(String[] args) {
		SpringApplication.run(IntelliChatApplication.class, args);
	}

}
