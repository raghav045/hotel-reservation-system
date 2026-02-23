package com.hrs.payment.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = { "com.hrs.payment.system", "com.hotel.common" })
@EnableDiscoveryClient
public class HrsPaymentSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(HrsPaymentSystemApplication.class, args);
	}

}
