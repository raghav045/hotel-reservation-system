package com.hrs.customer.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = { "com.hrs.customer.service", "com.hrs.common" })
public class HrsCustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(HrsCustomerServiceApplication.class, args);
	}

}
