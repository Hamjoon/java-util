package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getOut()}.
 */
public class Executor_getOut_8_SBDUTest {

    @Test
    public void testGetOut() {
        // Before any command is executed, getOut() should return null.
        Executor exec = new Executor();
        assertNull("Expected getOut() to be null before any execution", exec.getOut());

        // Choose a platform‑independent command that writes a known string to stdout.
        String[] command;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd.exe to run the built‑in echo command.
            command = new String[] { "cmd", "/c", "echo", "HelloWorld" };
        } else {
            // Unix/Linux/macOS: use /bin/sh to run echo.
            command = new String[] { "sh", "-c", "echo HelloWorld" };
        }

        // Execute the command.
        int exitCode = exec.exec(command);
        assertEquals("The command should exit with code 0", 0, exitCode);

        // Retrieve the output.
        String out = exec.getOut();
        assertNotNull("getOut() should not be null after execution", out);

        // The output may contain a trailing newline; trim it before comparison.
        String trimmed = out.trim();

        // Verify that the output matches the expected string.
        assertThat("The stdout should contain the echoed text", trimmed, Matchers.equalTo("HelloWorld"));
    }
}
