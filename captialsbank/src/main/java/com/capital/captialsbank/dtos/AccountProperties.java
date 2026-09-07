package com.capital.captialsbank.dtos;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "accounts")
public class AccountProperties {

    private BankDetails bankDetails = new BankDetails();

    @Getter
    @Setter
    public static class BankDetails {

        private String bankName;
        private String branchName;
        private String ifscCode;
        private Address address = new Address();
    }

    @Getter
    @Setter
    public static class Address {
        private String buildingName;
        private String street;
        private String area;
        private String city;
        private String district;
        private String state;
        private String country;
        private String postalCode;
    }


}
