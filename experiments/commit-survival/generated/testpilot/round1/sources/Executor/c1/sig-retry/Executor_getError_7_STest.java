package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getError()}.
 */
public class Executor_getError_7_STest {

    @Test
    public void testGetError() {
        // Create the Executor instance.
        Executor executor = new Executor();

        // Initially there should be no error.
        assertNull("Error should be null before any execution", executor.getError());

        // Execute a Runnable that throws an exception.
        // The Executor is expected to catch the exception internally.
        executor.execute(() -> {
            throw new RuntimeException("test error");
        });

        // After the failing Runnable, getError() should return a non‑null string containing the cause.
        String error = executor.getError();
        assertNotNull("Error should be populated after a failing task", error);
        assertThat("Error message should contain the thrown exception text",
                error, Matchers.containsString("test error"));
    }
}
