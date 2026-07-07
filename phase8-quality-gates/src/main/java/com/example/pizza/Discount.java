package com.example.pizza;

/** Simple logic so jacoco has something to measure coverage on. */
public class Discount {

    /** 10% off orders of 3+ pizzas, otherwise no discount. */
    public double apply(double total, int quantity) {
        if (quantity >= 3) {
            return total * 0.9;
        }
        return total;
    }
}

