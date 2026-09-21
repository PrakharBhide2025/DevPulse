package com.devpulse.config;

import com.devpulse.model.BuildEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.serializer.JsonSerializer;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic buildTopic() {
        return TopicBuilder.name("devpulse-builds")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public org.springframework.kafka.support.serializer.JsonDeserializer<BuildEvent> buildEventDeserializer() {
        return new org.springframework.kafka.support.serializer.JsonDeserializer<>(BuildEvent.class, false);
    }
}
