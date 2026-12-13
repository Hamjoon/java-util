package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getError()}.
 */
public class Executor_getError_7_SBDUTest {

    @Test
    public void testGetError() {
        Executor exec = new Executor();

        // Use a shell command that writes a known string to standard error.
        // The command works on Unix‑like systems (Linux/macOS). On Windows the test
        // will be skipped because "sh" is not available.
        String[] cmd = {"sh", "-c", "echo 'test error' 1>&2"};

        try {
            exec.exec(cmd);
        } catch (Exception e) {
            // If the command cannot be executed (e.g., on Windows), fail the test
            // with a clear message rather than an obscure exception.
            fail("Failed to execute test command: " + e.getMessage());
        }

        String error = exec.getError();
        assertNotNull("Error output should not be null after execution", error);
        // Trim to ignore trailing newline that the shell may add.
        assertThat(error.trim(), Matchers.containsString("test error"));

        // Ensure that standard output is empty (the command only writes to stderr).
        String out = exec.getOut();
        assertTrue("Standard output should be empty or null", out == null || out.trim().isEmpty());
    }
}
