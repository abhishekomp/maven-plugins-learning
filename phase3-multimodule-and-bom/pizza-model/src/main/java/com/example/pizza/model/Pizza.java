package com.example.pizza.model;

/**
 * A shared domain object. It lives in pizza-model so MULTIPLE other modules can reuse it
 * just by depending on pizza-model. This is the core reason multi-module projects exist:
 * share code via internal artifacts.
 */
public record Pizza(String name, int toppings) {

    public double price() {
        return 5.0 + (2.0 * toppings);
    }
}

