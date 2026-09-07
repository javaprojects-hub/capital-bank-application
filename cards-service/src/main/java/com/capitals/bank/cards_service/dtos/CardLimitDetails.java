package com.capitals.bank.cards_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Map;

@ConfigurationProperties(prefix = "app.card")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CardLimitDetails {

    BigDecimal  defaultDailyLimit;
    BigDecimal defaultMonthlyLimit;
    BigDecimal defaultTransactionLimit;
    Map<String, String> cardNumberPrefix;
}
