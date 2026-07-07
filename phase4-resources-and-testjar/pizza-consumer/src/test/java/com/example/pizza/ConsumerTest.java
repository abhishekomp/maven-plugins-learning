package com.example.pizza;

import com.example.pizza.support.PizzaFixtures; // <-- from another module's TEST-JAR
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsumerTest {

    @Test
    void reusesSharedFixtureFromTestJar() {
        // PizzaFixtures lives in pizza-testsupport's test code, reused here via the test-jar.
        assertTrue(PizzaFixtures.sampleMenu().contains("margherita"));
    }

    @Test
    void resourcePlaceholdersWereFilteredAtBuildTime() {
        Properties props = new AppInfo().load();
        // ${project.version} and ${app.name} were replaced by Maven during the build.
        assertEquals("1.0.0", props.getProperty("app.version"));
        assertEquals("Tony's Pizzeria", props.getProperty("app.name"));
    }
}

