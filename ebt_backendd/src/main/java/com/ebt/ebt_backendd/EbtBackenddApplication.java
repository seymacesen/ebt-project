package com.ebt.ebt_backendd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EbtBackenddApplication {

	public static void main(String[] args) {
		SpringApplication.run(EbtBackenddApplication.class, args);
	}

}