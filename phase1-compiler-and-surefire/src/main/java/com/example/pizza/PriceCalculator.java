package com.example.pizza;

/** A tiny bit of business logic so our unit test has something real to check. */
public class PriceCalculator {

    /** Price is a base of 5.0 plus 2.0 per extra topping. */
    public double priceFor(int toppings) {
        if (toppings < 0) {
            throw new IllegalArgumentException("toppings cannot be negative");
        }
        return 5.0 + (2.0 * toppings);
    }
}

