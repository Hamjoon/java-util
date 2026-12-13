package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getError_7_STest {

    @Test
    public void testGetError() {
        // Arrange: a Runnable that always throws an exception with a known message
        Runnable throwingRunnable = new Runnable() {
            @Override
            public void run() {
                throw new RuntimeException("Test error message");
            }
        };

        // Act: create the Executor with the throwing runnable and invoke it
        Executor executor = new Executor(throwingRunnable);

        // Before execution the error should be null
        assertNull("Error should be null before execution", executor.getError());

        // Execute the runnable (Executor implements Runnable, so we can call run directly)
        executor.run();

        // Assert: after execution the stored error message should match the exception message
        assertEquals("Test error message", executor.getError());
    }
}
