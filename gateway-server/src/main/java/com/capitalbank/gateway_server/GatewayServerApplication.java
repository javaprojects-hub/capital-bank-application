package com.capitalbank.gateway_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Mono;




@SpringBootApplication
@EnableDiscoveryClient
public class GatewayServerApplication {

	public static void main(String[] args) {

        SpringApplication.run(GatewayServerApplication.class, args);
	}

    @Bean
    public RouteLocator capitalBankCustomRouteLocator(RouteLocatorBuilder routeLocatorBuilder) {

        return routeLocatorBuilder.routes()
                .route("account-service", p -> p
                        .path("/capital-bank/accounts/**")
                        .filters(f -> f
                                .filter((exchange, chain) -> {

                                    long startTime = System.currentTimeMillis();

                                    return chain.filter(exchange)
                                            .then(Mono.fromRunnable(() -> {

                                                long endTime = System.currentTimeMillis();

                                                exchange.getResponse()
                                                        .getHeaders()
                                                        .add("X-Response-Time",
                                                                (endTime - startTime) + " ms");
                                            }));
                                })
                                .rewritePath(
                                        "/capital-bank/accounts/(?<segment>.*)",
                                        "/${segment}"
                                ).circuitBreaker(config -> config.setName("accountServiceCircuitBreaker"))
                        )
                        .uri("lb://ACCOUNT-SERVICE")
                )

                .route("cards-service", p -> p
                        .path("/capital-bank/card/**")
                        .filters(f -> f
                                .filter((exchange, chain) -> {

                                    long startTime = System.currentTimeMillis();

                                    return chain.filter(exchange)
                                            .then(Mono.fromRunnable(() -> {

                                                long endTime = System.currentTimeMillis();

                                                exchange.getResponse()
                                                        .getHeaders()
                                                        .add("X-Response-Time",
                                                                (endTime - startTime) + " ms");
                                            }));
                                })
                                .rewritePath(
                                        "/capital-bank/card/(?<segment>.*)",
                                        "/${segment}"
                                )
                        )
                        .uri("lb://CARDS-SERVICE")
                )

                .route("transaction-service", p -> p
                        .path("/capital-bank/transaction/**")
                        .filters(f -> f
                                .filter((exchange, chain) -> {

                                    long startTime = System.currentTimeMillis();

                                    return chain.filter(exchange)
                                            .then(Mono.fromRunnable(() -> {

                                                long endTime = System.currentTimeMillis();

                                                exchange.getResponse()
                                                        .getHeaders()
                                                        .add("X-Response-Time",
                                                                (endTime - startTime) + " ms");
                                            }));
                                })
                                .rewritePath(
                                        "/capital-bank/transaction/(?<segment>.*)",
                                        "/${segment}"
                                )
                        )
                        .uri("lb://TRANSACTION-SERVICE")
                )
                .build();
    }

    }

