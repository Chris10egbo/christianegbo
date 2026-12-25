package com.chris.christianegbo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ChristianegboApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChristianegboApplication.class, args);
	}

}
