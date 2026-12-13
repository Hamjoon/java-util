package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Executor#getError()}.
 */
public class Executor_getError_7_SBDTest {

    @Test
    public void testGetError() throws Exception {
        // Create an instance of Executor (assumes a public no‑arg constructor exists)
        Executor executor = new Executor();

        // By default the error field should be null (or empty). Verify the getter reflects that.
        String initialError = executor.getError();
        assertTrue("Initial error should be null or empty", initialError == null || initialError.isEmpty());

        // Use reflection to inject a known error string into the private _error field.
        Field errorField = Executor.class.getDeclaredField("_error");
        errorField.setAccessible(true);
        String expectedError = "Simulated error output";
        errorField.set(executor, expectedError);

        // Verify that getError() returns the value we injected.
        String actualError = executor.getError();
        assertEquals("getError() should return the injected error string", expectedError, actualError);
    }
}
