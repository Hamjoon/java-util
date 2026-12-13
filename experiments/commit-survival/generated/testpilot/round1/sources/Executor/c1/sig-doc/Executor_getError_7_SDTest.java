package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link Executor#getError()} method.
 */
public class Executor_getError_7_SDTest {

    @Test
    public void testGetError() throws Exception {
        // Create an Executor instance (the class provides a no‑arg constructor).
        Executor exec = new Executor();

        // Use reflection to set the private field that stores the error output.
        Field errorField = Executor.class.getDeclaredField("error");
        errorField.setAccessible(true);
        String expectedError = "Sample error output for testing";
        errorField.set(exec, expectedError);

        // Verify that getError() returns the value we injected.
        String actualError = exec.getError();
        assertEquals("getError() should return the error string that was set via reflection",
                     expectedError, actualError);
    }
}
