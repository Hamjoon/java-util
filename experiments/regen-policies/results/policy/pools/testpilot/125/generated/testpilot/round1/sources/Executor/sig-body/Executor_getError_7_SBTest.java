package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Executor_getError_7_SBTest {

    @Test
    public void testGetError() throws Exception {
        // Create a fresh Executor instance
        Executor executor = new Executor();

        // By default the error field should be null
        assertNull("Error should be null before any assignment", executor.getError());

        // Use reflection to inject a known error message into the private _error field
        Field errorField = Executor.class.getDeclaredField("_error");
        errorField.setAccessible(true);
        String expectedError = "Simulated failure message";
        errorField.set(executor, expectedError);

        // Verify that getError() returns the injected value
        String actualError = executor.getError();
        assertEquals("getError() should return the value stored in _error", expectedError, actualError);
    }
}
