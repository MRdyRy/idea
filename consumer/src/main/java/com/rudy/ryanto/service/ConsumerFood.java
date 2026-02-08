package com.rudy.ryanto.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rudy.ryanto.domain.Food;
import com.rudy.ryanto.domain.FoodDao;
import com.rudy.ryanto.repository.FoodRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class ConsumerFood {

    private final FoodRepository repository;

    @Value("${food.topic}")
    private String foodTopic;

    @Autowired
    private ObjectMapper objectMapper;

    public ConsumerFood(FoodRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "food.v1", containerFactory = "kafkaListenerContainerFactory")
    @Transactional
    public void consume(Food food, Acknowledgment acknowledgment) {
        FoodDao foodDao = objectMapper.convertValue(food, FoodDao.class);
        repository.save(foodDao);
        acknowledgment.acknowledge();
    }

}