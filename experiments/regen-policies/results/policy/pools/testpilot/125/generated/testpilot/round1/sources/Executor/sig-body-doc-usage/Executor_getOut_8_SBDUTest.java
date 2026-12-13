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
        Executor exec = new Executor();

        // Before any command is executed, getOut() should return null.
        assertNull("Expected getOut() to be null before any exec()", exec.getOut());

        // Choose a simple command that prints a known string.
        // Use OS‑specific shells to keep the test portable.
        String[] command;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd.exe to echo the text.
            command = new String[]{"cmd", "/c", "echo", "hello-world"};
        } else {
            // Unix/Linux/macOS: use sh to echo the text.
            command = new String[]{"sh", "-c", "echo hello-world"};
        }

        // Execute the command and verify it succeeded.
        int exitCode = exec.exec(command);
        assertEquals("Command should exit with code 0", 0, exitCode);

        // After execution, getOut() should contain the echoed text.
        String out = exec.getOut();
        assertNotNull("Expected getOut() to be non‑null after exec()", out);

        // The output may contain a trailing newline; trim before comparison.
        String trimmed = out.trim();
        assertThat("Output should contain the expected string",
                trimmed, Matchers.equalTo("hello-world"));
    }
}
