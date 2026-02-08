package com.rudy.ryanto.config;

import jakarta.annotation.PostConstruct;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.SingletonBeanRegistry;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.util.StringUtils;

import java.util.Arrays;

@Configuration
public class KafkaTopicConfig {

    @Value("${topics}")
    private String topics;


    final SingletonBeanRegistry beanRegistry;

    public KafkaTopicConfig(GenericApplicationContext context) {
        this.beanRegistry = context.getBeanFactory();
    }

    @PostConstruct
    public void createTopic() {
        if (StringUtils.hasText(topics)) {
            Arrays.stream(topics.split(",")).forEach(topic -> {
                NewTopic newTopic = TopicBuilder.name(topic).partitions(3).replicas(3).build();
                beanRegistry.registerSingleton(topic, newTopic);
            });
        }
    }
}
