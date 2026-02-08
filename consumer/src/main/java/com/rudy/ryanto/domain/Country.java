package com.rudy.ryanto.domain;

import jakarta.persistence.*;
import org.springframework.cglib.core.GeneratorStrategy;

@Entity
@Table(name = "Country")
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
}
