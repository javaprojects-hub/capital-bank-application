package com.capital.captialsbank.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    /* MARKED: Central topic definitions keep partitioning and retention consistent. */
    @Bean
    public NewTopic accountCreatedTopic() {

    
        return TopicBuilder.name("account-created")
                           .partitions(3)
                           .replicas(Integer.parseInt(
                                   System.getenv().getOrDefault(
                                           "KAFKA_TOPIC_REPLICATION_FACTOR", "1")))
                           .config(TopicConfig.RETENTION_MS_CONFIG, 
                            String.valueOf(7L * 24 * 60 * 60 * 1000)
                           )
                           .build();
    }

    @Bean
    public NewTopic moneyDepositedTopic() {
        return TopicBuilder.name("money-deposited")
                .partitions(3)
                .replicas(Integer.parseInt(
                        System.getenv().getOrDefault("KAFKA_TOPIC_REPLICATION_FACTOR", "1")))
                .config(TopicConfig.RETENTION_MS_CONFIG,
                        String.valueOf(30L * 24 * 60 * 60 * 1000))
                .build();
    }

    @Bean
    public NewTopic moneyWithdrawnTopic() {
        return TopicBuilder.name("money-withdrawn")
                .partitions(3)
                .replicas(Integer.parseInt(
                        System.getenv().getOrDefault("KAFKA_TOPIC_REPLICATION_FACTOR", "1")))
                .config(TopicConfig.RETENTION_MS_CONFIG,
                        String.valueOf(30L * 24 * 60 * 60 * 1000))
                .build();
    }

    /* MARKED: Each terminal-failure topic is kept for replay and incident diagnosis. */
    @Bean
    public NewTopic accountCreatedDltTopic() {
        return deadLetterTopic("account-created.DLT");
    }

    @Bean
    public NewTopic moneyDepositedDltTopic() {
        return deadLetterTopic("money-deposited.DLT");
    }

    @Bean
    public NewTopic moneyWithdrawnDltTopic() {
        return deadLetterTopic("money-withdrawn.DLT");
    }

    private NewTopic deadLetterTopic(String name) {
        return TopicBuilder.name(name)
                .partitions(3)
                .replicas(Integer.parseInt(
                        System.getenv().getOrDefault(
                                "KAFKA_TOPIC_REPLICATION_FACTOR", "1")))
                .config(TopicConfig.RETENTION_MS_CONFIG,
                        String.valueOf(365L * 24 * 60 * 60 * 1000))
                .build();
    }
}
