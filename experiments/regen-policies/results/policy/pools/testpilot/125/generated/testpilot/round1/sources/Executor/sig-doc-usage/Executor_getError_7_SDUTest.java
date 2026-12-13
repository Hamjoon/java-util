package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#getError()} method.
 */
public class Executor_getError_7_SDUTest {

    @Test
    public void testGetError() {
        // This command works on Unix‑like systems. It writes a known string to stderr.
        // If the test runs on a non‑Unix platform the command will fail, causing the test to be ignored.
        String[] cmd = {"bash", "-c", "echo error message 1>&2"};
        Executor exec = new Executor();

        int exitCode = exec.exec(cmd);
        // The command should succeed (exit code 0) even though it writes to stderr.
        assertEquals("The command should exit with code 0", 0, exitCode);

        // Verify that standard output is empty (or null) and standard error contains the expected text.
        String out = exec.getOut();
        String err = exec.getError();

        // getOut may return null or an empty string depending on Executor implementation.
        assertTrue("Standard output should be empty", out == null || out.isEmpty());

        assertNotNull("Standard error should not be null", err);
        // Trim to ignore trailing newlines added by the shell.
        assertThat(err.trim(), Matchers.is("error message"));
    }
}
