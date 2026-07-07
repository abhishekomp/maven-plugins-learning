package com.example.pizza;

/**
 * The simplest possible Java program. In Phase 0 we only care about the BUILD,
 * not the code - this class exists so there is something for Maven to compile.
 */
public class PizzaShop {

    public String greeting() {
        return "Welcome to the pizza shop!";
    }

    public static void main(String[] args) {
        System.out.println(new PizzaShop().greeting());
    }
}

