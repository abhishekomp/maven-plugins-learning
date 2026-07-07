package com.example.pizzatests;

import com.example.pizza.model.Pizza;   // <-- GENERATED at build time, not written by hand
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * If this test compiles and runs, it PROVES two things:
 *   1. openapi-generator created com.example.pizza.model.Pizza from the spec
 *   2. build-helper registered that generated folder so it got COMPILED and is on the classpath
 */
class GeneratedModelTest {

    @Test
    void usesTheGeneratedPizzaModel() {
        Pizza pizza = new Pizza().id(1L).name("margherita").toppings(2);
        assertEquals("margherita", pizza.getName());
        assertEquals(2, pizza.getToppings());
    }
}

