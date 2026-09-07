package com.capitals.bank.cards_service;

import com.capitals.bank.cards_service.dtos.CardLimitDetails;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@OpenAPIDefinition(
        info = @Info(
                title       = "Cards Service API",
                version     = "v1.0.0",
                description = "Manages debit/credit card lifecycle — issuance, activation, " +
                        "blocking, limits, controls, PIN management and transaction authorization.",
                contact = @Contact(
                        name  = "Banking Platform Team",
                        email = "platform@capitals.bank",
                        url   = "https://capitals.bank/support"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url  = "https://www.apache.org/licenses/LICENSE-2.0"
                ),
                termsOfService = "https://capitals.bank/terms"
        ),
        servers = {
                @Server(
                        url         = "http://localhost:8083",
                        description = "Local Development Server"
                ),
                @Server(
                        url         = "https://api-uat.capitals.bank",
                        description = "UAT / Staging Server"
                ),
                @Server(
                        url         = "https://api.capitals.bank",
                        description = "Production Server"
                )
        }
)
@EnableConfigurationProperties(CardLimitDetails.class)
@EnableDiscoveryClient
public class CardsServiceApplication {

	public static void main(String[] args) {

        SpringApplication.run(CardsServiceApplication.class, args);
	}

}
