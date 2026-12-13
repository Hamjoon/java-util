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
    public void testGetOut() throws Exception {
        // Create a fresh Executor instance.
        Executor executor = new Executor();

        // No command has been run yet – getOut() should return null.
        assertNull("Before any command is executed, getOut() must return null.", executor.getOut());

        // Run a simple command that writes a known string to standard output.
        // The command works on both Windows and Unix‑like systems.
        // On Windows we use 'cmd /c echo', on Unix we use 'sh -c echo'.
        String command = System.getProperty("os.name").toLowerCase().contains("win")
                ? "cmd /c echo JUnitTest"
                : "sh -c \"echo JUnitTest\"";

        // Execute the command.  The Executor API provides an exec(String) method
        // that blocks until the process finishes.
        executor.exec(command);

        // After execution, getOut() must return the captured output.
        String out = executor.getOut();
        assertNotNull("After a command is executed, getOut() must not be null.", out);

        // The captured output normally ends with a line‑separator; trim it for comparison.
        String trimmed = out.trim();

        // Verify that the output exactly matches the string we echoed.
        assertThat("The captured stdout should match the echoed text.", trimmed,
                Matchers.equalTo("JUnitTest"));
    }
}
