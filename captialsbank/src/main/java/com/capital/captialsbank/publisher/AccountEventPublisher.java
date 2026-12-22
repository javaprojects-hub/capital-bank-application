package com.capital.captialsbank.publisher;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.capital.captialsbank.events.AccountEventCreated;


@Component
public class AccountEventPublisher {

   
    private final GenericKafkaEventPublisher<AccountEventCreated> publisher;

    public AccountEventPublisher(GenericKafkaEventPublisher<AccountEventCreated> publisher) {

        this.publisher = publisher;
    }

    public void publishAccountCreated(AccountEventCreated event) {

        publisher.publish("account-created", event.accountNumber(), event);

    }
}
