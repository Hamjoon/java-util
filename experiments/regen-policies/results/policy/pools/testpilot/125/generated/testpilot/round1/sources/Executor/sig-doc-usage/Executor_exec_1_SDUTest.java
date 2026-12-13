package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#exec(String)} method.
 */
public class Executor_exec_1_SDUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // Choose a command that works on both Windows and Unix-like systems.
        String command;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use the built‑in cmd.exe to echo a string.
            command = "cmd /c echo HelloWorld";
        } else {
            // Unix/Linux/macOS: use the standard echo command.
            command = "echo HelloWorld";
        }

        // Execute the command.
        int exitCode = exec.exec(command);

        // Verify that the process finished successfully.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // Verify that the standard output contains the expected text.
        String out = exec.getOut();
        assertNotNull("Standard output should not be null", out);
        assertThat("Standard output should contain the echoed text",
                out.trim(), Matchers.containsString("HelloWorld"));

        // The error stream should be empty for a successful echo.
        String err = exec.getError();
        assertNotNull("Error output should not be null", err);
        assertTrue("Error output should be empty for a successful command", err.trim().isEmpty());
    }
}
