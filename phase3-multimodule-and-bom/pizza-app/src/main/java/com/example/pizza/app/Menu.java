package com.example.pizza.app;

import com.example.pizza.model.Pizza;        // <-- from the sibling module pizza-model
import org.apache.commons.lang3.StringUtils;  // <-- managed by the parent

public class Menu {

    public String describe(Pizza pizza) {
        return StringUtils.capitalize(pizza.name()) + " - $" + pizza.price();
    }
}

