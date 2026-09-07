package com.captialbank.transaction_service.config;


import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {

        return requestTemplate -> {

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            if (attributes != null) {

                String correlationId =
                        attributes.getRequest()
                                .getHeader("CapitalBank-Correlation-Id");

                if (correlationId != null) {

                    requestTemplate.header(
                            "CapitalBank-Correlation-Id",
                            correlationId);

                }
            }

        };

    }


}
