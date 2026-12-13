package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getError_7_STest {

    @Test
    public void testGetError() {
        // Arrange: a Runnable that always throws an exception with a known message
        Runnable throwingRunnable = () -> {
            throw new RuntimeException("Test error message");
        };

        // Act: create the Executor using the no‑arg constructor
        Executor executor = new Executor();

        // Before execution the error should be null
        assertNull("Error should be null before execution", executor.getError());

        // Execute the runnable using the Executor's execute method
        executor.execute(throwingRunnable);

        // Assert: after execution the stored error message should match the exception message
        assertEquals("Test error message", executor.getError());
    }
}
