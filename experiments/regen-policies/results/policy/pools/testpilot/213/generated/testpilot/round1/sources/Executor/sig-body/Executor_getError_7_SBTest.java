package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class Executor_getError_7_SBTest {

    @Test
    public void testGetError() throws Exception {
        // Create an Executor instance (assumes a public no‑arg constructor exists)
        Executor executor = new Executor();

        // By default the error field should be null
        assertNull("Error should be null before any operation", executor.getError());

        // Use reflection to inject a known error message into the private _error field
        Field errorField = Executor.class.getDeclaredField("_error");
        errorField.setAccessible(true);
        String expectedError = "simulated failure";
        errorField.set(executor, expectedError);

        // Verify that getError() returns the value we injected
        assertEquals("getError() should return the injected error message", expectedError, executor.getError());
    }
}
