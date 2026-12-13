package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getOut()}.
 */
public class Executor_getOut_8_SBDTest {

    @Test
    public void testGetOut() throws Exception {
        // Create a fresh Executor instance.
        Executor executor = new Executor();

        // Before any command is executed, getOut() should return null.
        assertNull("Expected getOut() to be null before any execution", executor.getOut());

        // Choose a platform‑independent command that writes a known string to stdout.
        String command = System.getProperty("os.name").toLowerCase().contains("win")
                ? "cmd /c echo HelloWorld"
                : "echo HelloWorld";

        // Execute the command.  The Executor class is expected to capture the output.
        executor.exec(command);

        // After execution, getOut() should return the captured output.
        String out = executor.getOut();
        assertNotNull("Expected getOut() to return a non‑null value after execution", out);

        // The captured output may contain a trailing newline; trim it before comparison.
        assertThat("Captured output should match the expected string",
                out.trim(), Matchers.equalTo("HelloWorld"));
    }
}
