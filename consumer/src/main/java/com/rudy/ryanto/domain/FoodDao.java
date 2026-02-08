package com.rudy.ryanto.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "Foods")
public class FoodDao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private double price;
}
