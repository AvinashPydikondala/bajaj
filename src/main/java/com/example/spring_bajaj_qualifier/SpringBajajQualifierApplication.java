package com.example.spring_bajaj_qualifier;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringBajajQualifierApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBajajQualifierApplication.class, args);
	}

	// Auto-run our service on startup
	@Bean
	CommandLineRunner run(AppService appService) {
		return args -> {
			appService.startFlow();
		};
	}
}
