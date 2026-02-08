package com.rudy.ryanto.sevice;

import com.rudy.ryanto.domain.Food;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class FoodProducer {

    @Value("${topic.name:food.v1}")
    private String topic;

    private final KafkaTemplate<String, Food> kafkaTemplate;

    public FoodProducer(KafkaTemplate<String, Food> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(Food food) {
        kafkaTemplate.send(topic, food.name(), food);
    }
}
