package com.ruzekiel.contract_ai_platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ContractAiPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(ContractAiPlatformApplication.class, args);
	}

}
