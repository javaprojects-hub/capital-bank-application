package com.capital.captialsbank.publisher;

import org.springframework.stereotype.Component;

import com.capital.captialsbank.events.MoneyDepositEvent;

@Component
public class DepositEventPublisher {

    private final GenericKafkaEventPublisher<MoneyDepositEvent> publisher;

    public DepositEventPublisher(
            GenericKafkaEventPublisher<MoneyDepositEvent> publisher) {
        this.publisher = publisher;
    }

    public void publishDeposit(MoneyDepositEvent event) {

        publisher.publish(
                "money-deposited",
                event.accountNumber(),
                event
        );
    }
}