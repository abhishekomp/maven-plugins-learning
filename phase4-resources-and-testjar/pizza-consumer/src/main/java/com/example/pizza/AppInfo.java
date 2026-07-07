package com.example.pizza;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads the filtered app.properties from the classpath. */
public class AppInfo {

    public Properties load() {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/app.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("could not read app.properties", e);
        }
        return props;
    }
}

