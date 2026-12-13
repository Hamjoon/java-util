package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link Executor#getError()} method.
 */
public class Executor_getError_7_SBTest {

    @Test
    public void testGetError() throws Exception {
        // Arrange: create an Executor instance and inject a known error string
        Executor executor = new Executor();                     // assumes a public no‑arg constructor
        String expectedError = "Simulated error for testing";

        // Use reflection to set the private _error field
        Field errorField = Executor.class.getDeclaredField("_error");
        errorField.setAccessible(true);
        errorField.set(executor, expectedError);

        // Act: retrieve the error via the public getter
        String actualError = executor.getError();

        // Assert: the getter should return the value we injected
        assertEquals("getError() should return the injected error string", expectedError, actualError);
    }
}
