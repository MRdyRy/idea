package com.rudy.ryanto.domain;

import java.io.Serializable;

public record Food(
        String name,
        double price
) implements Serializable {

}
