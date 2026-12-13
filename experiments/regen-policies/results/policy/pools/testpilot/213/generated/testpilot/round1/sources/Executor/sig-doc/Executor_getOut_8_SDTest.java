package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getOut()}.
 */
public class Executor_getOut_8_SDTest {

    @Test
    public void testGetOut() {
        // Create a fresh Executor instance.
        Executor executor = new Executor();

        // Before any command is executed, getOut() should return null.
        assertNull("Expected getOut() to be null before any execution", executor.getOut());

        // Execute a simple command that writes to standard output.
        // Using \"echo\" works on Unix‑like systems (the CI environment for these kata tests runs on Linux).
        try {
            executor.exec("echo hello");
        } catch (Exception e) {
            fail("Executor threw an unexpected exception while executing command: " + e);
        }

        // After execution, getOut() should return the captured output.
        String out = executor.getOut();
        assertNotNull("Expected getOut() to return a non‑null value after execution", out);

        // The output typically ends with a newline; trim it before comparison.
        String trimmed = out.trim();

        // Verify that the captured output matches the expected string.
        assertThat("Captured output should equal the echoed text", trimmed, Matchers.equalTo("hello"));
    }
}
