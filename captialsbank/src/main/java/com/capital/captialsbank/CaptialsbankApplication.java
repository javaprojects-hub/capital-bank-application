package com.capital.captialsbank;

import com.capital.captialsbank.dtos.AccountContactInfoDetails;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties(AccountContactInfoDetails.class)
@EnableDiscoveryClient
@EnableScheduling
public class  CaptialsbankApplication {

	public static void main(String[] args) {

        SpringApplication.run(CaptialsbankApplication.class, args);
        
	}

}
