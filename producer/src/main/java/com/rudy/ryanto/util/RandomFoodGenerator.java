package com.rudy.ryanto.util;

import com.rudy.ryanto.domain.Food;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class RandomFoodGenerator {

    private static final List<String> FOOD_NAME = List.of("Bakso", "Mie Ayam", "Gado Gado", "Rendang", "Opor", "Gulai");
    private final Random random = new Random();

    public Food generate() {
        return new Food(FOOD_NAME.get(random.nextInt(FOOD_NAME.size())),
                random.nextDouble());
    }
}