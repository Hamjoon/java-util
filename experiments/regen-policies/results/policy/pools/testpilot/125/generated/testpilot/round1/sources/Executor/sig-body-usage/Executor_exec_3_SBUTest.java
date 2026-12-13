package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#exec(String, String[])} method.
 * The test runs a harmless command that prints a known string to standard output.
 * It works on both Windows and Unix‑like platforms by selecting the appropriate command.
 */
public class Executor_exec_3_SBUTest {

    @Test
    public void testExec() {
        // Choose a command that prints a known token to stdout on any platform.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows: use cmd.exe to execute an echo.
            command = "cmd /c echo HelloWorld";
        } else {
            // Unix/Linux/macOS: /bin/echo is available.
            command = "echo HelloWorld";
        }

        Executor executor = new Executor();

        // Execute the command with no custom environment variables.
        int exitCode = executor.exec(command, null);

        // Verify that the process terminated successfully.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // Retrieve the captured standard output.
        String out = executor.getOut();
        assertNotNull("Standard output should not be null", out);

        // The output may contain a trailing newline; trim before checking.
        String trimmed = out.trim();

        // Verify that the expected token appears in the output.
        assertThat("Output should contain the echoed token",
                trimmed, Matchers.containsString("HelloWorld"));
    }
}
