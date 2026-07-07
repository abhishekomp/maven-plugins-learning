package com.example.pizza;

public class StuffedCrust {
    public String describe() {
        return "stuffed crust on " + new Dough().describe();
    }
}

