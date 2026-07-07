package com.example.pizza.support;

import java.util.List;

/**
 * A SHARED TEST FIXTURE. It lives under src/test/java in pizza-testsupport and is
 * published via the test-jar so OTHER modules can reuse it in their tests.
 *
 * In boost-system-test, the *commons* modules expose helpers like this as test-jars.
 */
public final class PizzaFixtures {

    private PizzaFixtures() {
    }

    /** A canned list of pizza names that many tests can share. */
    public static List<String> sampleMenu() {
        return List.of("margherita", "pepperoni", "hawaiian");
    }
}

