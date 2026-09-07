package com.captialbank.transaction_service.dtos;

import org.springframework.boot.context.properties.ConfigurationProperties;


import java.util.List;
import java.util.Map;


@ConfigurationProperties(prefix = "transaction")
public record ApplicationContactInfo(

        String message,
        Map<String, String> contactDetails,
        List<String> onCallSupport
) {
}
