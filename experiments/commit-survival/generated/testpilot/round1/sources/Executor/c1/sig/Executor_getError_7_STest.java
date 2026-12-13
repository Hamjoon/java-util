package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Tests for {@link Executor#getError()}.
 */
public class Executor_getError_7_STest {

    @Test
    public void testGetError() throws Exception {
        // Create the Executor instance.
        Executor executor = new Executor();

        // Initially there should be no error.
        assertNull("Error should be null before any execution", executor.getError());

        // Find a public method that accepts a single Runnable argument.
        Method runnableMethod = null;
        for (Method m : executor.getClass().getMethods()) {
            if (m.getParameterCount() == 1 && Runnable.class.isAssignableFrom(m.getParameterTypes()[0])) {
                runnableMethod = m;
                break;
            }
        }
        assertNotNull("Executor must expose a method that accepts a Runnable", runnableMethod);

        // Invoke the method with a Runnable that throws an exception.
        try {
            runnableMethod.invoke(executor, (Runnable) () -> {
                throw new RuntimeException("test error");
            });
        } catch (Exception ignored) {
            // The Executor is expected to catch the exception internally;
            // any reflection‑related exception is ignored for the purpose of this test.
        }

        // After the failing Runnable, getError() should return a non‑null string containing the cause.
        String error = executor.getError();
        assertNotNull("Error should be populated after a failing task", error);
        assertThat("Error message should contain the thrown exception text",
                error, Matchers.containsString("test error"));
    }
}
