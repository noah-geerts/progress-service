package com.noahgeerts.progress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ProgressApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProgressApplication.class, args);
	}

}
