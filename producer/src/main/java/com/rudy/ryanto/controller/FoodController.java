package com.rudy.ryanto.controller;

import com.rudy.ryanto.domain.Food;
import com.rudy.ryanto.sevice.FoodProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class FoodController {

    @Autowired
    private FoodProducer foodProducer;

    @PostMapping("/publish")
    public void tellHim(@RequestBody Food food) {
        try {
            foodProducer.send(food);
        }catch (Exception ex) {
            log.error("error happened during sending message caused ", ex);
        }
    }
}
