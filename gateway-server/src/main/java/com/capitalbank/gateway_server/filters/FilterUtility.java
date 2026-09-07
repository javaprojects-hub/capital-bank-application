package com.capitalbank.gateway_server.filters;


import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.List;

@Component
public class FilterUtility   {

    public static final String CORRELATION_ID = "CapitalBank-Correlation-Id" ;

    public String getCorrelationId(HttpHeaders requestHeaders) {

        if (requestHeaders.get(CORRELATION_ID) != null) {
            List<String> requestHeadersList =
                    requestHeaders.get(CORRELATION_ID);
            return requestHeadersList.stream().findFirst().get();
        }
        else {
            return null;
        }
    }

    public ServerWebExchange setRequestHeader(ServerWebExchange exchange, String headerName, String headerValue) {
        return exchange.mutate().request(exchange.getRequest().mutate().header(headerName, headerValue).build()).build();
    }

     public ServerWebExchange setCorrelationId(ServerWebExchange exchange, String correlationId) {
        return this.setRequestHeader(exchange, CORRELATION_ID, correlationId);
     }

}
