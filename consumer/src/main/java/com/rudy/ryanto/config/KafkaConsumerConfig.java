package com.rudy.ryanto.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.utils.ExponentialBackoff;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

import java.sql.SQLTransientConnectionException;
import java.sql.SQLTransientException;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapAddress;

    @Value("${max.retries:5")
    private int maxRetries;

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        return new DefaultKafkaConsumerFactory<>(config);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(ConsumerFactory<String, String> consumerFactory, KafkaTemplate<String, String> kafkaTemplate, ObjectProvider<KafkaListenerEndpointRegistry> registryProvider) {

        var factory = new ConcurrentKafkaListenerContainerFactory<String, String>();
        factory.setConsumerFactory(consumerFactory);
        var retryBackoff = new ExponentialBackOffWithMaxRetries(maxRetries);
        retryBackoff.setInitialInterval(1000);
        retryBackoff.setMultiplier(2.0);
        retryBackoff.setMaxInterval(30000);

        var registry = registryProvider.getIfAvailable();

        var errorHandler = getDefaultErrorHandler(kafkaTemplate, registry, retryBackoff);

        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

    private DefaultErrorHandler getDefaultErrorHandler(KafkaTemplate<String, String> kafkaTemplate, KafkaListenerEndpointRegistry registry, ExponentialBackOffWithMaxRetries retryBackoff) {
        var recover = new DeadLetterPublishingRecoverer(kafkaTemplate, (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));

        var errorHandler = new DefaultErrorHandler(recover, retryBackoff);
        errorHandler.setRetryListeners((record, ex, deliveryAttempt) -> {
            if(isDBDown(ex)) {
                if (null == registry)
                    return;
                var container = registry.getListenerContainer("food.v1");
                if (null != container && !container.isPauseRequested()) {
                    container.pause();
                }
            }
        });
        return errorHandler;
    }

    private boolean isDBDown(Throwable t) {
        return t instanceof SQLTransientException || t instanceof DataAccessResourceFailureException;
    }
}
