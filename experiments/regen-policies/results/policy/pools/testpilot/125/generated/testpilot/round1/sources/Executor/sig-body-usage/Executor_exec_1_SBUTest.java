package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * System Under Test: com.cedarsoftware.util.Executor#exec(String)
 *
 * This test verifies that the exec(String) method correctly launches a
 * simple command, returns a zero exit code, captures standard output,
 * and leaves the error stream empty. The command chosen works on both
 * Windows and Unix‑like platforms.
 */
public class Executor_exec_1_SBUTest {

    @Test
    public void testExec() {
        // Arrange: create the executor and decide on a cross‑platform command
        Executor executor = new Executor();
        String os = System.getProperty("os.name").toLowerCase();
        String command = os.contains("win") ? "cmd /c echo hello" : "echo hello";

        // Act: execute the command
        int exitCode = executor.exec(command);

        // Assert: exit code should be zero (success)
        assertEquals("Process should exit with code 0", 0, exitCode);

        // Assert: standard output should contain the expected text
        String out = executor.getOut();
        assertNotNull("Standard output should not be null", out);
        assertThat("Standard output should contain only the echoed word",
                out.trim(), Matchers.equalTo("hello"));

        // Assert: standard error should be empty (or null)
        String err = executor.getError();
        assertTrue("Standard error should be empty or null",
                err == null || err.isEmpty());
    }
}
