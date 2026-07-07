package com.example.pizza;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A UNIT test: it runs in-memory, fast, with no network or database.
 * surefire finds this class because its name ends in *Test and runs it in the `test` phase.
 */
class PriceCalculatorTest {

    private final PriceCalculator calculator = new PriceCalculator();

    @Test
    void basePriceHasNoToppings() {
        assertEquals(5.0, calculator.priceFor(0));
    }

    @Test
    void eachToppingAddsTwo() {
        assertEquals(9.0, calculator.priceFor(2));
    }

    @Test
    void negativeToppingsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.priceFor(-1));
    }
}

