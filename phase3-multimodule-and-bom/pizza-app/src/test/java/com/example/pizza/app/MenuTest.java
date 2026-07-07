package com.example.pizza.app;

import com.example.pizza.model.Pizza;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuTest {

    @Test
    void describesAPizzaUsingTheSharedModel() {
        // Pizza comes from pizza-model; this proves cross-module reuse works.
        String line = new Menu().describe(new Pizza("margherita", 2));
        assertEquals("Margherita - $9.0", line);
    }
}

