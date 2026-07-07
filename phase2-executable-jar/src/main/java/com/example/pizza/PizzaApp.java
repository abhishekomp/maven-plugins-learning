package com.example.pizza;

import org.apache.commons.lang3.StringUtils;

/**
 * A runnable program that USES a third-party library (commons-lang3).
 * That dependency must be bundled into the uber-jar, or `java -jar` would crash with
 * NoClassDefFoundError. Phase 2 proves the shade plugin bundles it.
 */
public class PizzaApp {

    public static void main(String[] args) {
        String name = args.length > 0 ? args[0] : "margherita";
        // StringUtils.capitalize comes from commons-lang3 - a real external dependency.
        System.out.println("Order received for: " + StringUtils.capitalize(name) + " pizza!");
    }
}

