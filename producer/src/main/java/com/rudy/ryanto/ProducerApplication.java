package com.rudy.ryanto;

import com.rudy.ryanto.sevice.FoodProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProducerApplication {

    @Autowired
    private FoodProducer foodProducer;

    static void main() {
        SpringApplication.run(ProducerApplication.class);
    }
}
