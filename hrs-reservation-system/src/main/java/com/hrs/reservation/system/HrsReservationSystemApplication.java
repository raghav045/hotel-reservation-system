package com.hrs.reservation.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = { "com.hrs.reservation.system", "com.hrs.common" })
@EnableDiscoveryClient
public class HrsReservationSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(HrsReservationSystemApplication.class, args);
	}

}
