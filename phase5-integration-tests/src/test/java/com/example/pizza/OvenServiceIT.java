package com.example.pizza;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * INTEGRATION test (name ends in *IT) -> run by FAILSAFE in the `integration-test` phase.
 *
 * In a real project this would start a server / database / Docker container and exercise
 * the system end-to-end. Here we just simulate "slow setup" so you can SEE that it does
 * NOT run during `mvn test`, only during `mvn verify`.
 */
class OvenServiceIT {

    @Test
    void bakesEndToEnd() throws InterruptedException {
        // Pretend we are waiting for a real oven/system to warm up.
        Thread.sleep(200);
        assertEquals("Baked hawaiian", new OvenService().bake("hawaiian"));
    }
}

