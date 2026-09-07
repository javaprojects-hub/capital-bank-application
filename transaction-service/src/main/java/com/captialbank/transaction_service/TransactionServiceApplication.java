package com.captialbank.transaction_service;


import com.captialbank.transaction_service.dtos.ApplicationContactInfo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication
@EnableConfigurationProperties(ApplicationContactInfo.class)
@EnableFeignClients("com.captialbank.transaction_service.client")
public class TransactionServiceApplication {

	public static void main(String[] args) {

        SpringApplication.run(TransactionServiceApplication.class, args);
	}

}
