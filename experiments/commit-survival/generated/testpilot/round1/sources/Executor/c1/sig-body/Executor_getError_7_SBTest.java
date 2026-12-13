package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Executor_getError_7_SBTest {

    @Test
    public void testGetError() throws Exception {
        // Create an instance of Executor
        Executor executor = new Executor();

        // Verify that the initial error is null
        assertNull("Initial error should be null", executor.getError());

        // Use reflection to set the private _error field
        String expectedError = "Test error message";
        Field errorField = Executor.class.getDeclaredField("_error");
        errorField.setAccessible(true);
        errorField.set(executor, expectedError);

        // Verify that getError returns the value we set
        assertEquals("getError should return the value set via reflection",
                     expectedError, executor.getError());
    }
}
