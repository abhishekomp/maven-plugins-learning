package com.example.pizza;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * UNIT test (name ends in *Test) -> run by SUREFIRE in the `test` phase.
 * Fast, no external systems.
 */
class OvenServiceTest {

    @Test
    void bakesAPizza() {
        assertEquals("Baked margherita", new OvenService().bake("margherita"));
    }
}

