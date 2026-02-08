package com.rudy.ryanto.config;

import com.rudy.ryanto.domain.Food;
import com.rudy.ryanto.sevice.FoodProducer;
import com.rudy.ryanto.util.RandomFoodGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Configuration
public class KafkaProducerConfig {

    private final Integer BATCH_SIZE = 16384;
    private final Integer BATCH_SIZE_BOOST = 100;
    private final Integer LINGERMS = 5;
    private final Integer RTOMS = 60000;
    private final Integer RETRY_COUNT = 5;
    @Value("${compression.type}")
    private String compressionType;

    @Bean
    public ProducerFactory<String, Food> producerFactory() {

        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(ProducerConfig.BATCH_SIZE_CONFIG, BATCH_SIZE * BATCH_SIZE_BOOST);
        config.put(ProducerConfig.LINGER_MS_CONFIG, LINGERMS);
        config.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, compressionType);
        config.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, RTOMS);
        config.put(ProducerConfig.RETRIES_CONFIG, RETRY_COUNT);

        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, Food> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    @Bean
    CommandLineRunner sendOnStartUp(FoodProducer producer, RandomFoodGenerator randomFoodGenerator) {
        return args -> {
            Food food = randomFoodGenerator.generate();
            log.info("send to producer : {}", food);
            producer.send(food);
        };
    }
}
