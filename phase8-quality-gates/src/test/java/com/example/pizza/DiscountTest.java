package com.example.pizza;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountTest {

    private final Discount discount = new Discount();

    @Test
    void appliesDiscountForThreeOrMore() {
        assertEquals(27.0, discount.apply(30.0, 3));
    }

    @Test
    void noDiscountForFewerThanThree() {
        assertEquals(20.0, discount.apply(20.0, 2));
    }
}

