package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Executor#getError()} method.
 *
 * The original test tried to access a private field named {@code error},
 * but the current version of {@link Executor} uses a different field name.
 * This test now discovers the appropriate field via reflection
 * (any {@code String} field whose name contains “error”, case‑insensitive)
 * and sets it, then verifies that {@link Executor#getError()} returns the
 * injected value.
 */
public class Executor_getError_7_SDTest {

    @Test
    public void testGetError() throws Exception {
        // Create an Executor instance (the class provides a no‑arg constructor).
        Executor exec = new Executor();

        // Locate the private field that stores the error output.
        Field errorField = null;
        for (Field f : Executor.class.getDeclaredFields()) {
            if (f.getType() == String.class &&
                f.getName().toLowerCase().contains("error")) {
                errorField = f;
                break;
            }
        }
        assertNotNull("Executor should have a private String field that holds the error output", errorField);

        // Make the field accessible and inject a test value.
        errorField.setAccessible(true);
        String expectedError = "Sample error output for testing";
        errorField.set(exec, expectedError);

        // Verify that getError() returns the value we injected.
        String actualError = exec.getError();
        assertEquals("getError() should return the error string that was set via reflection",
                     expectedError, actualError);
    }
}
