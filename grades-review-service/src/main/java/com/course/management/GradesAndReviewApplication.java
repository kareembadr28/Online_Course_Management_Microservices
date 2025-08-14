package com.course.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.course.management.Clients")
@EnableDiscoveryClient
public class GradesAndReviewApplication {
	public static void main(String[] args) {
		SpringApplication.run(GradesAndReviewApplication.class, args);
	}
}
