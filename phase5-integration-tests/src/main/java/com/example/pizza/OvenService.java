package com.example.pizza;

/** A small "service" that we will exercise from both a unit test and an integration test. */
public class OvenService {

    /** Pretend this talks to real hardware/another system in production. */
    public String bake(String pizza) {
        return "Baked " + pizza;
    }
}

