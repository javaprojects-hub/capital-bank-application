package com.capitalbank.gateway_server.filters;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import reactor.core.publisher.Mono;

@Configuration
public class ResponseTraceFilter {

    private static final Logger logger = LoggerFactory.getLogger(ResponseTraceFilter.class);


    private FilterUtility filterUtility;

    public ResponseTraceFilter(FilterUtility filterUtility) {
        this.filterUtility = filterUtility;
    }

    @Bean
    public GlobalFilter postFilter() {
        return (exchange, chain) -> {
            return  chain.filter(exchange).then(Mono.fromRunnable(()-> {
                 HttpHeaders headers = exchange.getRequest().getHeaders();
                 logger.info("Response headers: {}", headers);
                     String correlationId = filterUtility.getCorrelationId(headers);
                     logger.debug("update the correlation id to outbound headers {}", correlationId);
                exchange.getResponse()
                        .getHeaders()
                        .add(FilterUtility.CORRELATION_ID, correlationId);
                    }
            ));
        };
    }
}
